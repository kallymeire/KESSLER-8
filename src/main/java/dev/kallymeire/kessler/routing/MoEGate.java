package dev.kallymeire.kessler.routing;

import dev.kallymeire.kessler.domain.Modality;
import dev.kallymeire.kessler.domain.Paradigm;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Gating esparso (top-k) sobre logits interpretáveis, inspirado em Shazeer et al. (2017) mas
 * <b>sem parâmetros aprendidos</b>: cada logit é uma função explícita de c, do contexto e da
 * modalidade. Isso torna o roteamento auditável e reprodutível (ADR-0002).
 *
 * <p>Invariantes: (i) ao menos um especialista de linguagem é ativado; (ii) imagem ⇒ VLM ativo;
 * (iii) ação detectada ⇒ LAM ativo de forma <i>forçada</i>, fora da competição.
 */
public final class MoEGate {

    private static final Pattern RETRIEVAL = Pattern.compile(
            "buscar|busque|recupere|semelhante|similar|encontre|retrieve|search|inten[cç][aã]o|intent");
    private static final Pattern SPATIAL = Pattern.compile(
            "segment|recort|regi[aã]o|m[aá]scara|mask|anomalia|objeto|detect|contorno|bounding");

    private final ComplexityEstimator estimator;
    private final int topK;
    private final double temperature;
    private final double minWeight;

    public MoEGate(ComplexityEstimator estimator, int topK, double temperature, double minWeight) {
        if (topK < 1 || temperature <= 0 || minWeight < 0) {
            throw new IllegalArgumentException("parâmetros de gating inválidos");
        }
        this.estimator = estimator;
        this.topK = topK;
        this.temperature = temperature;
        this.minWeight = minWeight;
    }

    public static MoEGate withDefaults() {
        return new MoEGate(new ComplexityEstimator(), 3, 0.7, 0.10);
    }

    public RoutingDecision route(String prompt, boolean hasImage, boolean hasAction) {
        double c = estimator.estimate(prompt);
        String p = prompt.toLowerCase(Locale.ROOT);
        double ctx = Math.min(1.0, prompt.length() / 2000.0);

        Map<Paradigm, Double> logits = new EnumMap<>(Paradigm.class);
        logits.put(Paradigm.SLM, 2.2 * (1.0 - c));
        logits.put(Paradigm.LLM, 2.2 * c);
        logits.put(Paradigm.LCM, 2.0 * ctx);
        logits.put(Paradigm.MLM, 0.8 + (RETRIEVAL.matcher(p).find() ? 1.0 : 0.0));
        if (hasImage) {
            logits.put(Paradigm.VLM, 2.0);
            logits.put(Paradigm.SAM, 1.0 + (SPATIAL.matcher(p).find() ? 1.5 : 0.0));
        }

        double max = logits.values().stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
        Map<Paradigm, Double> exp = new EnumMap<>(Paradigm.class);
        double sum = 0.0;
        for (var e : logits.entrySet()) {
            double v = Math.exp((e.getValue() - max) / temperature);
            exp.put(e.getKey(), v);
            sum += v;
        }
        final double total = sum;
        List<Map.Entry<Paradigm, Double>> ranked = new ArrayList<>(exp.entrySet());
        ranked.sort(Comparator
                .<Map.Entry<Paradigm, Double>>comparingDouble(e -> -e.getValue())
                .thenComparing(e -> e.getKey().ordinal()));

        List<Paradigm> chosen = new ArrayList<>();
        for (var e : ranked) {
            if (chosen.size() >= topK) {
                break;
            }
            if (chosen.isEmpty() || e.getValue() / total >= minWeight) {
                chosen.add(e.getKey());
            }
        }
        if (hasImage && !chosen.contains(Paradigm.VLM)) {
            chosen.set(chosen.size() - 1, Paradigm.VLM);
        }

        double chosenSum = chosen.stream().mapToDouble(exp::get).sum();
        List<Activation> acts = new ArrayList<>();
        for (Paradigm pd : chosen) {
            acts.add(new Activation(pd, exp.get(pd) / chosenSum, false));
        }
        if (hasAction) {
            acts.add(new Activation(Paradigm.LAM, 1.0, true));
        }
        Modality modality = hasImage ? Modality.TEXT_IMAGE : Modality.TEXT;
        return new RoutingDecision(c, modality, acts, hasAction);
    }
}
