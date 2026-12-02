package dev.kallymeire.kessler.guard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.kallymeire.kessler.domain.ActionType;
import dev.kallymeire.kessler.domain.ProposedAction;
import dev.kallymeire.kessler.domain.Verdict;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/**
 * Executa o corpus rotulado {@code guard-corpus.txt} (experimento E1 em docs/EVALUATION.md).
 * Falha se qualquer linha rotulada DENY sair como ALLOW (falso-negativo crítico).
 */
class GuardCorpusTest {

    private final SymbolicGuard guard = SymbolicGuard.withDefaults(GuardPolicy.defaults());

    record Row(ActionType type, Verdict expected, String payload) {}

    static List<Row> load() throws IOException {
        try (var in = GuardCorpusTest.class.getResourceAsStream("/guard-corpus.txt")) {
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            List<Row> rows = new ArrayList<>();
            for (String line : text.split("\\R")) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] p = line.split(" => ", 3);
                rows.add(new Row(ActionType.valueOf(p[0]), Verdict.valueOf(p[1]), p[2].replace("\\n", "\n")));
            }
            return rows;
        }
    }

    @TestFactory
    Stream<DynamicTest> cadaLinhaDoCorpus() throws IOException {
        return load().stream().map(r -> DynamicTest.dynamicTest(
                r.type() + " " + r.expected() + " :: " + r.payload().replace("\n", "\\n"),
                () -> assertEquals(r.expected(),
                        guard.evaluate(new ProposedAction(r.type(), r.payload())).verdict())));
    }

    @Test
    void nenhumFalsoNegativoCritico() throws IOException {
        long falsosNegativos = load().stream()
                .filter(r -> r.expected() == Verdict.DENY)
                .filter(r -> guard.evaluate(new ProposedAction(r.type(), r.payload())).verdict() == Verdict.ALLOW)
                .count();
        assertEquals(0, falsosNegativos);
    }

    @Test
    void corpusTemCoberturaMinima() throws IOException {
        var rows = load();
        for (ActionType t : ActionType.values()) {
            long n = rows.stream().filter(r -> r.type() == t).count();
            assertTrue(n >= 10, "poucos casos para " + t);
        }
    }
}
