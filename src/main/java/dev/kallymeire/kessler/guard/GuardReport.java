package dev.kallymeire.kessler.guard;

import dev.kallymeire.kessler.domain.Verdict;
import java.util.List;

/** Relatório agregado da guarda: veredito = junção de todos os pareceres. */
public record GuardReport(Verdict verdict, List<Finding> findings) {

    public GuardReport {
        findings = List.copyOf(findings);
    }

    public static GuardReport of(List<Finding> findings) {
        Verdict v = Verdict.ALLOW;
        for (Finding f : findings) {
            v = Verdict.join(v, f.verdict());
        }
        return new GuardReport(v, findings);
    }
}
