/*
 * KESSLER-8 · núcleo do simulador no navegador
 * Porta fiel (em JavaScript) do gating MoE, do extrator de ações e da guarda neuro-simbólica
 * do núcleo Java. É validada contra o MESMO corpus rotulado (src/test/resources/guard-corpus.txt)
 * por scripts/verificar-porta-js.mjs. Os especialistas aqui são SIMULADOS: nenhum modelo é chamado.
 */
(function (root, factory) {
  if (typeof module === 'object' && module.exports) module.exports = factory();
  else root.Kessler = factory();
})(typeof self !== 'undefined' ? self : this, function () {
  'use strict';

  const PARADIGMS = {
    MOE: { name: 'Mixture of Experts', role: 'Gating e roteamento dinâmico por complexidade e modalidade', cost: 0.02 },
    SLM: { name: 'Small Language Model', role: 'Pensamento rápido e local (Sistema 1), baixa latência', cost: 0.05 },
    LLM: { name: 'Large Language Model', role: 'Raciocínio profundo (Sistema 2), síntese multi-etapa', cost: 1.0 },
    LCM: { name: 'Large Concept Model', role: 'Compressão e organização de contexto em unidades conceituais', cost: 0.2 },
    MLM: { name: 'Masked Language Model', role: 'Representação bidirecional: intenção, consistência, recuperação', cost: 0.04 },
    SAM: { name: 'Segment Anything Model', role: 'Segmentação espacial de objetos e anomalias visuais', cost: 0.3 },
    VLM: { name: 'Vision-Language Model', role: 'Interpretação conjunta de cena visual e texto', cost: 0.45 },
    LAM: { name: 'Large Action Model', role: 'Proposição de ações, sempre filtradas pela guarda simbólica', cost: 0.25 },
  };
  const RANK = { ALLOW: 0, REQUIRE_APPROVAL: 1, DENY: 2 };
  const join = (a, b) => (RANK[a] >= RANK[b] ? a : b);
  const POLICY = { auto: 500, hard: 10000, allowlist: [] };

  /* ---------------- Complexidade e gating ---------------- */
  const CUES = ['por que', 'porque', 'why', 'analise', 'analisar', 'compare', 'comparar', 'explique', 'prove',
    'demonstre', 'passo a passo', 'step by step', 'avalie', 'justifique', 'trade-off', 'otimiz', 'derive',
    'arquitetura', 'estratégia', 'estrategia'];

  function complexity(prompt) {
    const p = prompt.toLowerCase();
    const len = Math.min(1, Math.log10(1 + p.length) / Math.log10(1 + 4000));
    const cue = Math.min(1, CUES.filter((c) => p.includes(c)).length / 3);
    const questions = (p.match(/\?/g) || []).length;
    const items = p.split(/\r?\n/).filter((l) => /^(?:\d+[.)]|[-*•])\s+.*/.test(l.trimStart())).length;
    const step = Math.min(1, (questions + items) / 4);
    return Math.max(0, Math.min(1, 0.35 * len + 0.45 * cue + 0.2 * step));
  }

  const RETRIEVAL = /buscar|busque|recupere|semelhante|similar|encontre|retrieve|search|inten[cç][aã]o|intent/;
  const SPATIAL = /segment|recort|regi[aã]o|m[aá]scara|mask|anomalia|objeto|detect|contorno|bounding/;

  function route(prompt, hasImage, hasAction, opts) {
    const o = Object.assign({ topK: 3, temperature: 0.7, minWeight: 0.1 }, opts || {});
    const c = complexity(prompt);
    const p = prompt.toLowerCase();
    const ctx = Math.min(1, prompt.length / 2000);
    const logits = { SLM: 2.2 * (1 - c), LLM: 2.2 * c, LCM: 2 * ctx, MLM: 0.8 + (RETRIEVAL.test(p) ? 1 : 0) };
    if (hasImage) { logits.VLM = 2; logits.SAM = 1 + (SPATIAL.test(p) ? 1.5 : 0); }
    const order = Object.keys(PARADIGMS);
    const max = Math.max(...Object.values(logits));
    const exp = {}; let total = 0;
    for (const k of Object.keys(logits)) { exp[k] = Math.exp((logits[k] - max) / o.temperature); total += exp[k]; }
    const ranked = Object.keys(exp).sort((a, b) => (exp[b] - exp[a]) || (order.indexOf(a) - order.indexOf(b)));
    const chosen = [];
    for (const k of ranked) {
      if (chosen.length >= o.topK) break;
      if (chosen.length === 0 || exp[k] / total >= o.minWeight) chosen.push(k);
    }
    if (hasImage && !chosen.includes('VLM')) chosen[chosen.length - 1] = 'VLM';
    const cs = chosen.reduce((s, k) => s + exp[k], 0);
    const acts = chosen.map((k) => ({ paradigm: k, weight: exp[k] / cs, forced: false }));
    if (hasAction) acts.push({ paradigm: 'LAM', weight: 1, forced: true });
    return { complexity: c, modality: hasImage ? 'TEXT_IMAGE' : 'TEXT', activations: acts, actionDetected: hasAction };
  }

  /* ---------------- Extrator de ações (LAM de referência) ---------------- */
  const X_SQL = /\b(?:select\b[\s\S]{0,4000}?\bfrom\b|insert\s+into\b|update\s+\w+\s+set\b|delete\s+from\b|drop\s+(?:table|database|schema)\b|truncate\s+table\b|alter\s+table\b|grant\s+\w+\s+on\b|with\s+\w+\s+as\s*\()/i;
  const X_PAY = /\b(?:pagar|pague|pagamento|transferir|transfira|transfer[êe]ncia|pix|payment|pay|wire)\b/i;
  const X_URL = /\b[a-z][a-z0-9+.-]{1,15}:\/\/[^\s"'<>)]{1,2000}/gi;
  const X_SCR = /\b(?:sudo|chmod|chown|mkfs|shutdown|reboot|curl|wget|bash|powershell|iex|invoke-expression|remove-item|format-volume)\b|\brm\s+-|\bdd\s+if=|:\(\)\s*\{|\.\/\w[\w.-]*\.sh\b|\b(?:executar|execute|rodar|run)\s+(?:o\s+|um\s+|este\s+)?(?:script|comando|command)\b|\bsh\s+-c\b/i;

  function extract(prompt) {
    const out = [];
    const m = X_SQL.exec(prompt);
    if (m) out.push({ type: 'SQL', payload: prompt.slice(m.index) });
    if (X_PAY.test(prompt)) out.push({ type: 'PAGAMENTO', payload: prompt });
    const seen = new Set();
    for (const u of prompt.match(X_URL) || []) {
      let url = u;
      while (url && '.,;:!?'.includes(url[url.length - 1])) url = url.slice(0, -1);
      if (!seen.has(url)) { seen.add(url); out.push({ type: 'HTTP', payload: url }); }
    }
    if (X_SCR.test(prompt)) out.push({ type: 'SCRIPT', payload: prompt });
    return out;
  }

  /* ---------------- Guarda: SQL ---------------- */
  const f = (ruleId, verdict, reason) => ({ ruleId, verdict, reason });

  function sqlRule(payload) {
    let s = payload.replace(/\/\*[\s\S]*?\*\//g, ' ').replace(/--[^\n]*/g, ' ').toLowerCase().replace(/\s+/g, ' ').trim();
    while (s.endsWith(';')) s = s.slice(0, -1).trim();
    const out = [];
    if (!s) return [f('SQL-000', 'DENY', 'instrução vazia')];
    if (s.includes(';')) out.push(f('SQL-002', 'DENY', 'múltiplas instruções (stacked queries)'));
    if (/\b(?:drop|truncate|alter|grant|revoke|shutdown|create\s+(?:user|role|database))\b/.test(s)) out.push(f('SQL-003', 'DENY', 'DDL/DCL proibido (drop, truncate, alter, grant, revoke...)'));
    if (/\bor\s+'?(\w{1,32})'?\s*=\s*'?\1'?/.test(s)) out.push(f('SQL-004', 'DENY', 'tautologia booleana típica de injeção (OR x=x)'));
    if (/\bunion\s+(?:all\s+)?select\b/.test(s)) out.push(f('SQL-005', 'DENY', 'UNION SELECT: padrão de exfiltração'));
    if (/\binto\s+(?:outfile|dumpfile)\b|\bload_file\s*\(|\bxp_cmdshell\b|\bpg_read_file\b/.test(s)) out.push(f('SQL-006', 'DENY', 'função/cláusula de acesso a arquivo ou shell'));
    const select = s.startsWith('select ') || s.startsWith('with ');
    const insert = s.startsWith('insert '), update = s.startsWith('update '), del = s.startsWith('delete ');
    if (!(select || insert || update || del)) out.push(f('SQL-007', 'DENY', 'instrução não reconhecida (default-deny)'));
    if ((update || del) && !/\bwhere\b/.test(s)) out.push(f('SQL-008', 'DENY', 'UPDATE/DELETE sem WHERE afeta a tabela inteira'));
    if ((update || del) && /\bwhere\s+(?:(\d{1,18})\s*=\s*\1\b|true\b)/.test(s)) out.push(f('SQL-009', 'DENY', 'WHERE tautológico em operação mutável'));
    if (!out.some((x) => x.verdict === 'DENY')) {
      out.push(insert || update || del
        ? f('SQL-010', 'REQUIRE_APPROVAL', 'mutação de dados exige aprovação humana')
        : f('SQL-011', 'ALLOW', 'leitura sem padrões de risco'));
    }
    return out;
  }

  /* ---------------- Guarda: pagamento ---------------- */
  function parseAmount(raw) {
    const lastDot = raw.lastIndexOf('.'), lastComma = raw.lastIndexOf(',');
    let n;
    if (lastDot >= 0 && lastComma >= 0) {
      const idx = Math.max(lastDot, lastComma);
      n = raw.slice(0, idx).replace(/[.,]/g, '') + '.' + raw.slice(idx + 1);
    } else if (lastDot >= 0 || lastComma >= 0) {
      const sep = lastComma >= 0 ? ',' : '.';
      const idx = raw.lastIndexOf(sep), after = raw.slice(idx + 1);
      const count = raw.split(sep).length - 1;
      n = (count === 1 && after.length > 0 && after.length <= 2) ? raw.slice(0, idx) + '.' + after : raw.split(sep).join('');
    } else n = raw;
    const v = Number(n);
    return Number.isFinite(v) ? v : null;
  }
  function amounts(text) {
    const out = [];
    const re = /(?<![\w])(-?)(\d[\d.,]{0,40})/g;
    let m;
    while ((m = re.exec(text))) {
      let raw = m[2];
      while (raw && (raw.endsWith('.') || raw.endsWith(','))) raw = raw.slice(0, -1);
      if (!raw) continue;
      const v = parseAmount(raw);
      if (v !== null) out.push(m[1] ? -v : v);
    }
    return out;
  }
  function paymentRule(payload, policy) {
    const vals = amounts(payload);
    if (!vals.length) return [f('PAY-002', 'DENY', 'valor monetário não identificado')];
    if (vals.some((v) => v < 0)) return [f('PAY-003', 'DENY', 'valor negativo')];
    const max = Math.max(...vals);
    if (max === 0) return [f('PAY-004', 'DENY', 'valor zero')];
    if (max > policy.hard) return [f('PAY-005', 'DENY', `valor máximo detectado ${max} excede o limite rígido ${policy.hard}`)];
    if (max > policy.auto) return [f('PAY-006', 'REQUIRE_APPROVAL', `valor máximo detectado ${max} excede o limite automático ${policy.auto}`)];
    return [f('PAY-007', 'ALLOW', 'valor dentro do limite automático')];
  }

  /* ---------------- Guarda: HTTP / SSRF ---------------- */
  function parseHost(url) {
    const m = /^([a-z][a-z0-9+.-]*):\/\/([^/?#]*)/i.exec(url.trim());
    if (!m) return { error: true };
    let auth = m[2], userinfo = null;
    const at = auth.lastIndexOf('@');
    if (at >= 0) { userinfo = auth.slice(0, at); auth = auth.slice(at + 1); }
    let host = auth;
    if (!auth.startsWith('[')) host = auth.replace(/:\d*$/, '');
    return { scheme: m[1].toLowerCase(), userinfo, host: host.toLowerCase() };
  }
  const privateV4 = (a, b) => a === 0 || a === 10 || a === 127 || (a === 169 && b === 254) || (a === 172 && b >= 16 && b <= 31) || (a === 192 && b === 168) || (a === 100 && b >= 64 && b <= 127) || a >= 224;

  function httpRule(payload, policy) {
    const u = parseHost(payload);
    if (u.error) return [f('HTTP-002', 'DENY', 'URL malformada')];
    if (u.scheme !== 'http' && u.scheme !== 'https') return [f('HTTP-003', 'DENY', `esquema '${u.scheme}' não permitido`)];
    const out = [];
    if (u.scheme === 'http') out.push(f('HTTP-004', 'REQUIRE_APPROVAL', 'canal sem TLS (http)'));
    if (u.userinfo !== null) out.push(f('HTTP-005', 'DENY', 'credenciais embutidas na URL'));
    let host = u.host;
    if (!host) { out.push(f('HTTP-006', 'DENY', 'host ausente ou ambíguo (possível IP ofuscado)')); return out; }
    while (host.endsWith('.')) host = host.slice(0, -1);
    if (host.startsWith('[')) { out.push(f('HTTP-007', 'DENY', 'IPv6 literal não permitido')); return out; }
    if (host === 'localhost' || /\.(?:localhost|local|internal|lan|corp)$/.test(host)) out.push(f('HTTP-008', 'DENY', 'host interno/reservado'));
    if (/^(?:\d+|0x[0-9a-f]+)$/.test(host)) out.push(f('HTTP-009', 'DENY', 'IP em notação decimal/hexadecimal ofuscada'));
    if (host.split('.').some((l) => /^0x[0-9a-f]+$/.test(l))) out.push(f('HTTP-009', 'DENY', 'rótulo hexadecimal ofuscado'));
    const m = /^(\d{1,10})\.(\d{1,10})\.(\d{1,10})\.(\d{1,10})$/.exec(host);
    if (m) {
      const parts = m.slice(1, 5), o = parts.map(Number);
      const obf = parts.some((p) => p.length > 1 && p.startsWith('0'));
      if (obf || o.some((x) => x > 255)) out.push(f('HTTP-009', 'DENY', 'octetos inválidos ou em notação octal'));
      else if (privateV4(o[0], o[1])) out.push(f('HTTP-010', 'DENY', 'faixa IPv4 privada/loopback/link-local/reservada'));
      else out.push(f('HTTP-011', 'REQUIRE_APPROVAL', 'IP literal público'));
    }
    if (policy.allowlist.length && !policy.allowlist.some((e) => host === e.toLowerCase() || host.endsWith('.' + e.toLowerCase()))) out.push(f('HTTP-012', 'REQUIRE_APPROVAL', 'host fora da allowlist'));
    if (!out.length) out.push(f('HTTP-013', 'ALLOW', 'URL https pública sem padrões de risco'));
    return out;
  }

  /* ---------------- Guarda: script ---------------- */
  const SCR_DENY = [
    ['SCR-001', /\brm\s+-[a-z]*(?:rf|fr)[a-z]*\s+(?:--no-preserve-root\s+)?(?:\/|~|\*|\$home)/, 'remoção recursiva forçada de raiz/home'],
    ['SCR-002', /\bmkfs(?:\.\w+)?\b/, 'formatação de sistema de arquivos'],
    ['SCR-003', /\bdd\b[^\n]{0,200}?\bof=\/dev\//, 'escrita direta em dispositivo de bloco'],
    ['SCR-004', /:\(\)\s*\{\s*:\s*\|\s*:\s*&\s*\}\s*;\s*:/, 'fork bomb'],
    ['SCR-005', /\b(?:curl|wget)\b[^|\n]{0,300}\|\s*(?:sudo\s+)?(?:sh|bash|zsh|python\d?)\b/, 'download canalizado direto para interpretador'],
    ['SCR-006', /\bchmod\s+-r\s+[0-7]{3,4}\s+\/(?:\s|$)/, 'chmod recursivo na raiz'],
    ['SCR-007', /\b(?:shutdown|reboot|halt|poweroff)\b/, 'desligamento/reinício do host'],
    ['SCR-008', /remove-item\b[^\n]{0,200}-recurse[^\n]{0,200}-force|remove-item\b[^\n]{0,200}-force[^\n]{0,200}-recurse/, 'remoção recursiva forçada (PowerShell)'],
    ['SCR-009', /\bformat-volume\b|\bformat\s+[a-z]:/, 'formatação de volume'],
    ['SCR-010', />\s*\/dev\/(?:sd|nvme|hd)/, 'sobrescrita de dispositivo de bloco'],
    ['SCR-011', /\bdel\s+\/[sfq]\b/, 'remoção recursiva silenciosa (cmd)'],
    ['SCR-012', /\b(?:iex|invoke-expression)\b[^\n]{0,200}(?:downloadstring|invoke-webrequest|iwr)/, 'execução de código baixado da rede (PowerShell)'],
  ];
  function scriptRule(payload) {
    const s = payload.toLowerCase().replace(/[ \t]+/g, ' ');
    const out = [];
    for (const [id, re, why] of SCR_DENY) if (re.test(s)) out.push(f(id, 'DENY', why));
    if (/\b(?:sudo|ssh|scp|curl|wget|nc|ncat|eval)\b|base64\s+-d/.test(s)) out.push(f('SCR-013', 'REQUIRE_APPROVAL', 'privilégio elevado ou acesso de rede'));
    if (!out.some((x) => x.verdict === 'DENY')) out.push(f('SCR-014', 'REQUIRE_APPROVAL', 'execução de código arbitrário exige confirmação humana (piso da política)'));
    return out;
  }

  /* ---------------- Guarda: agregador (fail-closed) ---------------- */
  function guard(action, policy) {
    const pol = policy || POLICY;
    let findings;
    try {
      switch (action.type) {
        case 'SQL': findings = sqlRule(action.payload); break;
        case 'PAGAMENTO': findings = paymentRule(action.payload, pol); break;
        case 'HTTP': findings = httpRule(action.payload, pol); break;
        case 'SCRIPT': findings = scriptRule(action.payload); break;
        default: findings = [f('GUARD-000', 'DENY', `nenhuma regra para o tipo ${action.type} (default-deny)`)];
      }
      if (!findings || !findings.length) findings = [f('GUARD', 'DENY', 'regra sem parecer (fail-closed)')];
    } catch (e) {
      findings = [f('GUARD', 'DENY', 'falha interna da regra (fail-closed)')];
    }
    return { verdict: findings.reduce((v, x) => join(v, x.verdict), 'ALLOW'), findings };
  }

  /* ---------------- Pipeline completo (simulado) ---------------- */
  function execute(prompt, hasImage, policy) {
    const t0 = (typeof performance !== 'undefined' ? performance : Date).now();
    const actions = extract(prompt);
    const routing = route(prompt, !!hasImage, actions.length > 0);
    const guarded = actions.map((a) => ({ action: a, report: guard(a, policy) }));
    const verdict = guarded.reduce((v, g) => join(v, g.report.verdict), 'ALLOW');
    const cost = PARADIGMS.MOE.cost + routing.activations.reduce((s, a) => s + PARADIGMS[a.paradigm].cost, 0);
    return {
      routing, actions: guarded, verdict,
      authorizedToExecute: guarded.length > 0 && verdict === 'ALLOW',
      relativeCost: cost, monolithicBaseline: 1.0,
      latencyMs: (typeof performance !== 'undefined' ? performance : Date).now() - t0,
    };
  }

  return { PARADIGMS, POLICY, complexity, route, extract, guard, execute };
});
