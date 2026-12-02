package dev.kallymeire.kessler.guard;

import java.math.BigDecimal;
import java.util.List;

/**
 * Parâmetros configuráveis da política da guarda.
 *
 * @param autoApproveLimit pagamentos até este valor passam sem aprovação humana
 * @param hardLimit        pagamentos acima deste valor são negados incondicionalmente
 * @param httpAllowlist    se não vazia, hosts fora da lista exigem aprovação humana
 */
public record GuardPolicy(BigDecimal autoApproveLimit, BigDecimal hardLimit, List<String> httpAllowlist) {

    public GuardPolicy {
        if (autoApproveLimit.signum() < 0 || hardLimit.compareTo(autoApproveLimit) < 0) {
            throw new IllegalArgumentException("exige 0 <= autoApproveLimit <= hardLimit");
        }
        httpAllowlist = List.copyOf(httpAllowlist);
    }

    public static GuardPolicy defaults() {
        return new GuardPolicy(new BigDecimal("500"), new BigDecimal("10000"), List.of());
    }
}
