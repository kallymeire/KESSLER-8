package dev.kallymeire.kessler.routing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.kallymeire.kessler.domain.Paradigm;
import java.util.List;
import org.junit.jupiter.api.Test;

class MoEGateTest {

    private final MoEGate gate = MoEGate.withDefaults();

    private static double weight(RoutingDecision d, Paradigm p) {
        return d.activations().stream().filter(a -> a.paradigm() == p).mapToDouble(Activation::weight).findFirst().orElse(0.0);
    }

    @Test
    void entradaSimples_prefereSLM_eNaoAtivaLLM() {
        var d = gate.route("oi", false, false);
        assertTrue(d.complexity() < 0.2);
        assertTrue(weight(d, Paradigm.SLM) > 0.5);
        assertEquals(0.0, weight(d, Paradigm.LLM));
    }

    @Test
    void entradaComplexa_prefereLLM() {
        String p = "Explique passo a passo por que a arquitetura X é melhor que Y e compare os trade-off? Justifique.\n1. a\n2. b\n3. c";
        var d = gate.route(p, false, false);
        assertTrue(d.complexity() > 0.6);
        assertTrue(weight(d, Paradigm.LLM) > weight(d, Paradigm.SLM));
    }

    @Test
    void imagem_sempreAtivaVLM() {
        var d = gate.route("o que há nesta foto?", true, false);
        assertTrue(weight(d, Paradigm.VLM) > 0.0);
    }

    @Test
    void acao_ativaLAMComoForcado() {
        var d = gate.route("apague a tabela", false, true);
        var lam = d.activations().stream().filter(a -> a.paradigm() == Paradigm.LAM).findFirst().orElseThrow();
        assertTrue(lam.forced());
    }

    @Test
    void semAcao_naoAtivaLAM() {
        var d = gate.route("bom dia", false, false);
        assertFalse(d.activations().stream().anyMatch(a -> a.paradigm() == Paradigm.LAM));
    }

    @Test
    void pesosNaoForcadosSomamUm_eRespeitamTopK() {
        for (String s : List.of("oi", "compare e analise a arquitetura, por que?", "x".repeat(3000))) {
            var d = gate.route(s, true, true);
            double sum = d.activations().stream().filter(a -> !a.forced()).mapToDouble(Activation::weight).sum();
            assertEquals(1.0, sum, 1e-9);
            assertTrue(d.activations().stream().filter(a -> !a.forced()).count() <= 3);
        }
    }

    @Test
    void complexidadeSempreEmZeroUm() {
        for (String s : List.of("a", "?".repeat(500), "por que ".repeat(500))) {
            double c = new ComplexityEstimator().estimate(s);
            assertTrue(c >= 0.0 && c <= 1.0);
        }
    }
}
