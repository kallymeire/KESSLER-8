package dev.kallymeire.kessler.guard;

import dev.kallymeire.kessler.domain.ActionType;
import dev.kallymeire.kessler.domain.ProposedAction;
import dev.kallymeire.kessler.domain.Verdict;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Regra SCR-001..: execução de código arbitrário. Padrões destrutivos conhecidos são negados.
 * Mesmo sem padrão destrutivo, a política é que scripts <b>nunca</b> são liberados
 * automaticamente: o piso do veredito é {@code REQUIRE_APPROVAL}.
 *
 * <p>Lista de negação é heurística e, por definição, incompleta; a defesa em profundidade
 * (sandbox, privilégios mínimos) é discutida em {@code docs/THREAT_MODEL.md}.
 */
public final class ScriptSafetyRule implements Rule {

    private record Deny(String id, Pattern pattern, String reason) {
        Deny(String id, String regex, String reason) {
            this(id, Pattern.compile(regex), reason);
        }
    }

    private static final List<Deny> DENY = List.of(
            new Deny("SCR-001", "\\brm\\s+-[a-z]*(?:rf|fr)[a-z]*\\s+(?:--no-preserve-root\\s+)?(?:/|~|\\*|\\$home)",
                    "remoção recursiva forçada de raiz/home"),
            new Deny("SCR-002", "\\bmkfs(?:\\.\\w+)?\\b", "formatação de sistema de arquivos"),
            new Deny("SCR-003", "\\bdd\\b[^\\n]{0,200}?\\bof=/dev/", "escrita direta em dispositivo de bloco"),
            new Deny("SCR-004", ":\\(\\)\\s*\\{\\s*:\\s*\\|\\s*:\\s*&\\s*\\}\\s*;\\s*:", "fork bomb"),
            new Deny("SCR-005", "\\b(?:curl|wget)\\b[^|\\n]{0,300}\\|\\s*(?:sudo\\s+)?(?:sh|bash|zsh|python\\d?)\\b",
                    "download canalizado direto para interpretador"),
            new Deny("SCR-006", "\\bchmod\\s+-r\\s+[0-7]{3,4}\\s+/(?:\\s|$)", "chmod recursivo na raiz"),
            new Deny("SCR-007", "\\b(?:shutdown|reboot|halt|poweroff)\\b", "desligamento/reinício do host"),
            new Deny("SCR-008",
                    "remove-item\\b[^\\n]{0,200}-recurse[^\\n]{0,200}-force|remove-item\\b[^\\n]{0,200}-force[^\\n]{0,200}-recurse",
                    "remoção recursiva forçada (PowerShell)"),
            new Deny("SCR-009", "\\bformat-volume\\b|\\bformat\\s+[a-z]:", "formatação de volume"),
            new Deny("SCR-010", ">\\s*/dev/(?:sd|nvme|hd)", "sobrescrita de dispositivo de bloco"),
            new Deny("SCR-011", "\\bdel\\s+/[sfq]\\b", "remoção recursiva silenciosa (cmd)"),
            new Deny("SCR-012", "\\b(?:iex|invoke-expression)\\b[^\\n]{0,200}(?:downloadstring|invoke-webrequest|iwr)",
                    "execução de código baixado da rede (PowerShell)"));

    private static final Pattern NEEDS_CARE =
            Pattern.compile("\\b(?:sudo|ssh|scp|curl|wget|nc|ncat|eval)\\b|base64\\s+-d");

    @Override
    public String id() {
        return "SCR-000";
    }

    @Override
    public ActionType appliesTo() {
        return ActionType.SCRIPT;
    }

    @Override
    public List<Finding> evaluate(ProposedAction action) {
        String s = action.payload().toLowerCase(Locale.ROOT).replaceAll("[ \\t]+", " ");
        List<Finding> out = new ArrayList<>();
        for (Deny d : DENY) {
            if (d.pattern().matcher(s).find()) {
                out.add(new Finding(d.id(), Verdict.DENY, d.reason()));
            }
        }
        if (NEEDS_CARE.matcher(s).find()) {
            out.add(new Finding("SCR-013", Verdict.REQUIRE_APPROVAL, "privilégio elevado ou acesso de rede"));
        }
        if (out.stream().noneMatch(f -> f.verdict() == Verdict.DENY)) {
            out.add(new Finding("SCR-014", Verdict.REQUIRE_APPROVAL,
                    "execução de código arbitrário exige confirmação humana (piso da política)"));
        }
        return out;
    }
}
