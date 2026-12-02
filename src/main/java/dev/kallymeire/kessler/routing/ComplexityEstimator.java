package dev.kallymeire.kessler.routing;

import java.util.List;
import java.util.Locale;

/**
 * Estimador de complexidade c ∈ [0,1]: combinação linear de três características observáveis
 * do texto (tamanho em escala log, marcadores de raciocínio, estrutura multi-etapa).
 *
 * <pre>c = 0,35·len + 0,45·cue + 0,20·step</pre>
 *
 * É um estimador <b>heurístico e interpretável</b>; os pesos são hipóteses a calibrar
 * (ver {@code docs/EVALUATION.md}, experimento E2).
 */
public final class ComplexityEstimator {

    static final List<String> REASONING_CUES = List.of(
            "por que", "porque", "why", "analise", "analisar", "compare", "comparar", "explique",
            "prove", "demonstre", "passo a passo", "step by step", "avalie", "justifique",
            "trade-off", "otimiz", "derive", "arquitetura", "estratégia", "estrategia");

    public double estimate(String prompt) {
        String p = prompt.toLowerCase(Locale.ROOT);
        double len = Math.min(1.0, Math.log10(1.0 + p.length()) / Math.log10(1.0 + 4000.0));

        long cues = REASONING_CUES.stream().filter(p::contains).count();
        double cue = Math.min(1.0, cues / 3.0);

        long questions = p.chars().filter(ch -> ch == '?').count();
        long items = p.lines().filter(l -> l.stripLeading().matches("^(?:\\d+[.)]|[-*•])\\s+.*")).count();
        double step = Math.min(1.0, (questions + items) / 4.0);

        double c = 0.35 * len + 0.45 * cue + 0.20 * step;
        return Math.max(0.0, Math.min(1.0, c));
    }
}
