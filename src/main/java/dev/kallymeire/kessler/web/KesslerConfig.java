package dev.kallymeire.kessler.web;

import dev.kallymeire.kessler.engine.CognitiveEngine;
import dev.kallymeire.kessler.experts.Expert;
import dev.kallymeire.kessler.experts.ReferenceExpert;
import dev.kallymeire.kessler.domain.Paradigm;
import dev.kallymeire.kessler.guard.GuardPolicy;
import dev.kallymeire.kessler.guard.SymbolicGuard;
import dev.kallymeire.kessler.routing.ActionExtractor;
import dev.kallymeire.kessler.routing.ComplexityEstimator;
import dev.kallymeire.kessler.routing.MoEGate;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(KesslerProperties.class)
public class KesslerConfig {

    @Bean
    GuardPolicy guardPolicy(KesslerProperties props) {
        GuardPolicy d = GuardPolicy.defaults();
        var g = props.guard();
        if (g == null) {
            return d;
        }
        BigDecimal auto = g.autoApproveLimit() != null ? g.autoApproveLimit() : d.autoApproveLimit();
        BigDecimal hard = g.hardLimit() != null ? g.hardLimit() : d.hardLimit();
        List<String> allow = g.httpAllowlist() != null ? g.httpAllowlist() : d.httpAllowlist();
        return new GuardPolicy(auto, hard, allow);
    }

    @Bean
    SymbolicGuard symbolicGuard(GuardPolicy policy) {
        return SymbolicGuard.withDefaults(policy);
    }

    @Bean
    MoEGate moeGate(KesslerProperties props) {
        var m = props.moe();
        int k = m != null && m.topK() != null ? m.topK() : 3;
        double t = m != null && m.temperature() != null ? m.temperature() : 0.7;
        double w = m != null && m.minWeight() != null ? m.minWeight() : 0.10;
        return new MoEGate(new ComplexityEstimator(), k, t, w);
    }

    @Bean
    CognitiveEngine cognitiveEngine(MoEGate gate, SymbolicGuard guard) {
        List<Expert> experts = Arrays.stream(Paradigm.values())
                .filter(p -> p != Paradigm.MOE)
                .<Expert>map(ReferenceExpert::new)
                .toList();
        return new CognitiveEngine(new ActionExtractor(), gate, guard, experts);
    }
}
