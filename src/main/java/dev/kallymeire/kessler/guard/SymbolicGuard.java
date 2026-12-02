package dev.kallymeire.kessler.guard;

import dev.kallymeire.kessler.domain.ProposedAction;
import dev.kallymeire.kessler.domain.Verdict;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda neuro-simbólica: monitor de referência determinístico entre o LAM e o mundo.
 *
 * <p>Propriedades (provadas em {@code docs/FORMAL_SPECIFICATION.md}):
 * <ul>
 *   <li><b>P1 fail-closed</b>: exceção em regra, regra sem parecer ou tipo sem regra ⇒ DENY;</li>
 *   <li><b>P2 monotonicidade</b>: adicionar regras nunca reduz o veredito;</li>
 *   <li><b>P3 independência do gating</b>: o veredito não depende de quais especialistas foram ativados.</li>
 * </ul>
 */
public final class SymbolicGuard {

    private final List<Rule> rules;

    public SymbolicGuard(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    public static SymbolicGuard withDefaults(GuardPolicy policy) {
        return new SymbolicGuard(List.of(
                new SqlSafetyRule(),
                new PaymentLimitRule(policy),
                new HttpSsrfRule(policy),
                new ScriptSafetyRule()));
    }

    public GuardReport evaluate(ProposedAction action) {
        List<Finding> all = new ArrayList<>();
        boolean anyApplicable = false;
        for (Rule rule : rules) {
            if (rule.appliesTo() != action.type()) {
                continue;
            }
            anyApplicable = true;
            try {
                List<Finding> f = rule.evaluate(action);
                if (f == null || f.isEmpty()) {
                    all.add(new Finding(rule.id(), Verdict.DENY, "regra sem parecer (fail-closed)"));
                } else {
                    all.addAll(f);
                }
            } catch (RuntimeException e) {
                all.add(new Finding(rule.id(), Verdict.DENY, "falha interna da regra (fail-closed)"));
            }
        }
        if (!anyApplicable) {
            all.add(new Finding("GUARD-000", Verdict.DENY, "nenhuma regra para o tipo " + action.type() + " (default-deny)"));
        }
        return GuardReport.of(all);
    }
}
