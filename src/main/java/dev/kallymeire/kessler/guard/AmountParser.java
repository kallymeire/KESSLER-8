package dev.kallymeire.kessler.guard;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extrai valores monetários de texto livre, aceitando os formatos {@code 1.500,00}, {@code 1,500.00},
 * {@code 1500} e {@code 10.5}. Um número negativo é reconhecido quando o sinal '-' precede
 * imediatamente os dígitos e não está colado a uma palavra (evita datas como 2026-12-01).
 */
public final class AmountParser {

    private static final Pattern TOKEN = Pattern.compile("(?<![\\w])(-?)(\\d[\\d.,]{0,40})");

    private AmountParser() {}

    public static List<BigDecimal> parseAll(String text) {
        List<BigDecimal> out = new ArrayList<>();
        Matcher m = TOKEN.matcher(text);
        while (m.find()) {
            String raw = m.group(2);
            while (!raw.isEmpty() && (raw.endsWith(".") || raw.endsWith(","))) {
                raw = raw.substring(0, raw.length() - 1);
            }
            if (raw.isEmpty()) {
                continue;
            }
            boolean negative = !m.group(1).isEmpty();
            parse(raw).ifPresent(v -> out.add(negative ? v.negate() : v));
        }
        return out;
    }

    static Optional<BigDecimal> parse(String raw) {
        int lastDot = raw.lastIndexOf('.');
        int lastComma = raw.lastIndexOf(',');
        String normalized;
        if (lastDot >= 0 && lastComma >= 0) {
            int idx = Math.max(lastDot, lastComma);
            normalized = raw.substring(0, idx).replace(".", "").replace(",", "") + "." + raw.substring(idx + 1);
        } else if (lastDot >= 0 || lastComma >= 0) {
            char sep = lastComma >= 0 ? ',' : '.';
            int idx = raw.lastIndexOf(sep);
            String after = raw.substring(idx + 1);
            long count = raw.chars().filter(c -> c == sep).count();
            if (count == 1 && !after.isEmpty() && after.length() <= 2) {
                normalized = raw.substring(0, idx) + "." + after;
            } else {
                normalized = raw.replace(String.valueOf(sep), "");
            }
        } else {
            normalized = raw;
        }
        try {
            return Optional.of(new BigDecimal(normalized));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
