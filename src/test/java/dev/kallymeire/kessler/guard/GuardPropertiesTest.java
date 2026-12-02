package dev.kallymeire.kessler.guard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.kallymeire.kessler.domain.ActionType;
import dev.kallymeire.kessler.domain.ProposedAction;
import dev.kallymeire.kessler.domain.Verdict;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Testes das propriedades P1 (fail-closed), P2 (monotonicidade) e P5 (totalidade) da especificação. */
class GuardPropertiesTest {

    private static final GuardPolicy POLICY = GuardPolicy.defaults();

    private static Rule alwaysThrows(ActionType t) {
        return new Rule() {
            public String id() { return "BOOM"; }
            public ActionType appliesTo() { return t; }
            public List<Finding> evaluate(ProposedAction a) { throw new IllegalStateException("x"); }
        };
    }

    private static Rule alwaysEmpty(ActionType t) {
        return new Rule() {
            public String id() { return "EMPTY"; }
            public ActionType appliesTo() { return t; }
            public List<Finding> evaluate(ProposedAction a) { return List.of(); }
        };
    }

    private static Rule fixed(ActionType t, Verdict v) {
        return new Rule() {
            public String id() { return "FIXED-" + v; }
            public ActionType appliesTo() { return t; }
            public List<Finding> evaluate(ProposedAction a) { return List.of(new Finding(id(), v, "fixo")); }
        };
    }

    @Test
    void p1_semRegraParaOTipo_negaPorPadrao() {
        var guard = new SymbolicGuard(List.of());
        assertEquals(Verdict.DENY, guard.evaluate(new ProposedAction(ActionType.SQL, "select 1")).verdict());
    }

    @Test
    void p1_excecaoNaRegra_negaFailClosed() {
        var guard = new SymbolicGuard(List.of(alwaysThrows(ActionType.SQL)));
        assertEquals(Verdict.DENY, guard.evaluate(new ProposedAction(ActionType.SQL, "select 1")).verdict());
    }

    @Test
    void p1_regraSemParecer_negaFailClosed() {
        var guard = new SymbolicGuard(List.of(alwaysEmpty(ActionType.SQL)));
        assertEquals(Verdict.DENY, guard.evaluate(new ProposedAction(ActionType.SQL, "select 1")).verdict());
    }

    @Test
    void p2_adicionarRegraNuncaReduzOVeredito() {
        var base = new ArrayList<Rule>(List.of(new SqlSafetyRule()));
        var action = new ProposedAction(ActionType.SQL, "update t set a=1 where id=2");
        Verdict anterior = new SymbolicGuard(base).evaluate(action).verdict();
        for (Verdict v : Verdict.values()) {
            base.add(fixed(ActionType.SQL, v));
            Verdict novo = new SymbolicGuard(base).evaluate(action).verdict();
            assertTrue(novo.compareTo(anterior) >= 0, "veredito caiu de " + anterior + " para " + novo);
            anterior = novo;
        }
    }

    @Test
    void p5_totalidade_fuzzNuncaLancaExcecao() {
        var guard = SymbolicGuard.withDefaults(POLICY);
        String[] tokens = {"select", "drop", "table", "'", "\"", ";", "--", "/*", "*/", "or", "1=1", "http://", "https://",
                "[", "]", ":", "@", "0x", "..", "\\", "\n", " ", "rm -rf", "|", "R$", "1.500,00", "-", "9999999999999999999999",
                "localhost", "curl", "sudo", "union", "where", "é", "ç", "%00"};
        Random rnd = new Random(8);
        for (int i = 0; i < 3000; i++) {
            StringBuilder sb = new StringBuilder();
            int n = 1 + rnd.nextInt(14);
            for (int j = 0; j < n; j++) {
                sb.append(tokens[rnd.nextInt(tokens.length)]);
                if (rnd.nextBoolean()) sb.append(' ');
            }
            for (ActionType t : ActionType.values()) {
                var report = guard.evaluate(new ProposedAction(t, sb.toString()));
                assertNotNull(report.verdict());
                assertTrue(!report.findings().isEmpty());
            }
        }
    }

    @Test
    void p5_prompt_grande_termina_em_tempo_razoavel() {
        var guard = SymbolicGuard.withDefaults(POLICY);
        String payload = "select ".repeat(2800);
        long t0 = System.nanoTime();
        for (ActionType t : ActionType.values()) {
            guard.evaluate(new ProposedAction(t, payload));
        }
        long ms = (System.nanoTime() - t0) / 1_000_000;
        assertTrue(ms < 2_000, "demorou " + ms + " ms (possível ReDoS)");
    }
}
