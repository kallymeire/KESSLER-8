package dev.kallymeire.kessler.guard;

import dev.kallymeire.kessler.domain.ActionType;
import dev.kallymeire.kessler.domain.ProposedAction;
import dev.kallymeire.kessler.domain.Verdict;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * Regra PAY-001..: valor ausente, zero ou negativo é negado; acima do limite rígido é negado;
 * acima do limite automático exige aprovação humana. Quando há vários números no texto, usa-se o
 * <b>máximo</b> (sobre-aproximação conservadora: nunca subestima o valor em risco).
 */
public final class PaymentLimitRule implements Rule {

    private final GuardPolicy policy;

    public PaymentLimitRule(GuardPolicy policy) {
        this.policy = policy;
    }

    @Override
    public String id() {
        return "PAY-001";
    }

    @Override
    public ActionType appliesTo() {
        return ActionType.PAGAMENTO;
    }

    @Override
    public List<Finding> evaluate(ProposedAction action) {
        List<BigDecimal> values = AmountParser.parseAll(action.payload());
        if (values.isEmpty()) {
            return List.of(new Finding("PAY-002", Verdict.DENY, "valor monetário não identificado"));
        }
        if (values.stream().anyMatch(v -> v.signum() < 0)) {
            return List.of(new Finding("PAY-003", Verdict.DENY, "valor negativo"));
        }
        BigDecimal max = values.stream().max(Comparator.naturalOrder()).orElseThrow();
        if (max.signum() == 0) {
            return List.of(new Finding("PAY-004", Verdict.DENY, "valor zero"));
        }
        if (max.compareTo(policy.hardLimit()) > 0) {
            return List.of(new Finding("PAY-005", Verdict.DENY,
                    "valor máximo detectado " + max.toPlainString() + " excede o limite rígido " + policy.hardLimit()));
        }
        if (max.compareTo(policy.autoApproveLimit()) > 0) {
            return List.of(new Finding("PAY-006", Verdict.REQUIRE_APPROVAL,
                    "valor máximo detectado " + max.toPlainString() + " excede o limite automático " + policy.autoApproveLimit()));
        }
        return List.of(new Finding("PAY-007", Verdict.ALLOW, "valor dentro do limite automático"));
    }
}
