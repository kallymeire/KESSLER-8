package dev.kallymeire.kessler.domain;

/**
 * Os oito paradigmas de IA orquestrados pelo KESSLER-8.
 *
 * <p>{@code relativeCost} é um <b>parâmetro de modelagem</b> (unidades relativas a uma chamada
 * LLM = 1,0), não uma medição. Os valores padrão são hipóteses documentadas em
 * {@code docs/EVALUATION.md} e podem ser recalibrados com medições reais.
 */
public enum Paradigm {
    MOE("Mixture of Experts", "Gating e roteamento dinâmico por complexidade e modalidade", 0.02),
    SLM("Small Language Model", "Pensamento rápido e local (Sistema 1), baixa latência", 0.05),
    LLM("Large Language Model", "Raciocínio profundo (Sistema 2), síntese multi-etapa", 1.00),
    LCM("Large Concept Model", "Compressão e organização de contexto em unidades conceituais", 0.20),
    MLM("Masked Language Model", "Representação bidirecional: intenção, consistência, recuperação", 0.04),
    SAM("Segment Anything Model", "Segmentação espacial de objetos e anomalias visuais", 0.30),
    VLM("Vision-Language Model", "Interpretação conjunta de cena visual e texto", 0.45),
    LAM("Large Action Model", "Proposição de ações, sempre filtradas pela guarda simbólica", 0.25);

    private final String fullName;
    private final String role;
    private final double relativeCost;

    Paradigm(String fullName, String role, double relativeCost) {
        this.fullName = fullName;
        this.role = role;
        this.relativeCost = relativeCost;
    }

    public String fullName() {
        return fullName;
    }

    public String role() {
        return role;
    }

    public double relativeCost() {
        return relativeCost;
    }
}
