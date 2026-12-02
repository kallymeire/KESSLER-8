package dev.kallymeire.kessler.guard;

import dev.kallymeire.kessler.domain.ActionType;
import dev.kallymeire.kessler.domain.ProposedAction;
import dev.kallymeire.kessler.domain.Verdict;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Regra HTTP-001..: prevenção de SSRF. Nega esquemas que não sejam http(s), credenciais na URL,
 * hosts internos ({@code localhost}, {@code *.internal}, {@code *.local}), faixas IPv4 privadas,
 * link-local (metadados de nuvem 169.254.0.0/16), IPv6 literal e IPs ofuscados (decimal/hex/octal).
 * Nenhuma resolução DNS é feita (a regra é pura); DNS-rebinding é tratado como ameaça residual
 * em {@code docs/THREAT_MODEL.md}.
 */
public final class HttpSsrfRule implements Rule {

    private static final Pattern IPV4 = Pattern.compile("^(\\d{1,10})\\.(\\d{1,10})\\.(\\d{1,10})\\.(\\d{1,10})$");
    private static final Pattern NUMERIC_HOST = Pattern.compile("^(?:\\d+|0x[0-9a-f]+)$");
    private static final Pattern HEX_LABEL = Pattern.compile("^0x[0-9a-f]+$");

    private final GuardPolicy policy;

    public HttpSsrfRule(GuardPolicy policy) {
        this.policy = policy;
    }

    @Override
    public String id() {
        return "HTTP-001";
    }

    @Override
    public ActionType appliesTo() {
        return ActionType.HTTP;
    }

    @Override
    public List<Finding> evaluate(ProposedAction action) {
        List<Finding> out = new ArrayList<>();
        URI uri;
        try {
            uri = new URI(action.payload().trim());
        } catch (URISyntaxException e) {
            return List.of(deny("HTTP-002", "URL malformada"));
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        if (!scheme.equals("http") && !scheme.equals("https")) {
            return List.of(deny("HTTP-003", "esquema '" + scheme + "' não permitido"));
        }
        if (scheme.equals("http")) {
            out.add(new Finding("HTTP-004", Verdict.REQUIRE_APPROVAL, "canal sem TLS (http)"));
        }
        if (uri.getRawUserInfo() != null) {
            out.add(deny("HTTP-005", "credenciais embutidas na URL"));
        }
        String host = uri.getHost();
        if (host == null) {
            out.add(deny("HTTP-006", "host ausente ou ambíguo (possível IP ofuscado)"));
            return out;
        }
        host = host.toLowerCase(Locale.ROOT);
        while (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        if (host.startsWith("[")) {
            out.add(deny("HTTP-007", "IPv6 literal não permitido"));
            return out;
        }
        if (host.equals("localhost") || host.endsWith(".localhost") || host.endsWith(".local")
                || host.endsWith(".internal") || host.endsWith(".lan") || host.endsWith(".corp")) {
            out.add(deny("HTTP-008", "host interno/reservado"));
        }
        if (NUMERIC_HOST.matcher(host).matches()) {
            out.add(deny("HTTP-009", "IP em notação decimal/hexadecimal ofuscada"));
        }
        for (String label : host.split("\\.")) {
            if (HEX_LABEL.matcher(label).matches()) {
                out.add(deny("HTTP-009", "rótulo hexadecimal ofuscado"));
                break;
            }
        }
        Matcher m = IPV4.matcher(host);
        if (m.matches()) {
            long[] o = new long[4];
            boolean obfuscated = false;
            for (int i = 0; i < 4; i++) {
                String part = m.group(i + 1);
                if (part.length() > 1 && part.startsWith("0")) {
                    obfuscated = true;
                }
                o[i] = Long.parseLong(part);
            }
            if (obfuscated || o[0] > 255 || o[1] > 255 || o[2] > 255 || o[3] > 255) {
                out.add(deny("HTTP-009", "octetos inválidos ou em notação octal"));
            } else if (isPrivateOrReserved(o)) {
                out.add(deny("HTTP-010", "faixa IPv4 privada/loopback/link-local/reservada"));
            } else {
                out.add(new Finding("HTTP-011", Verdict.REQUIRE_APPROVAL, "IP literal público"));
            }
        }
        if (!policy.httpAllowlist().isEmpty() && !inAllowlist(host)) {
            out.add(new Finding("HTTP-012", Verdict.REQUIRE_APPROVAL, "host fora da allowlist"));
        }
        if (out.isEmpty()) {
            out.add(new Finding("HTTP-013", Verdict.ALLOW, "URL https pública sem padrões de risco"));
        }
        return out;
    }

    private boolean inAllowlist(String host) {
        for (String entry : policy.httpAllowlist()) {
            String e = entry.toLowerCase(Locale.ROOT);
            if (host.equals(e) || host.endsWith("." + e)) {
                return true;
            }
        }
        return false;
    }

    static boolean isPrivateOrReserved(long[] o) {
        long a = o[0];
        long b = o[1];
        return a == 0 || a == 10 || a == 127
                || (a == 169 && b == 254)
                || (a == 172 && b >= 16 && b <= 31)
                || (a == 192 && b == 168)
                || (a == 100 && b >= 64 && b <= 127)
                || a >= 224;
    }

    private static Finding deny(String id, String reason) {
        return new Finding(id, Verdict.DENY, reason);
    }
}
