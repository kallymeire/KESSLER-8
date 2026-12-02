package dev.kallymeire.kessler.web;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Propriedades {@code kessler.*} do application.yml. Valores ausentes caem nos padrões da política. */
@ConfigurationProperties(prefix = "kessler")
public record KesslerProperties(Guard guard, Moe moe) {

    public record Guard(BigDecimal autoApproveLimit, BigDecimal hardLimit, List<String> httpAllowlist) {}

    public record Moe(Integer topK, Double temperature, Double minWeight) {}
}
