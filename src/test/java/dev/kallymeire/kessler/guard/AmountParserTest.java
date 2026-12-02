package dev.kallymeire.kessler.guard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

class AmountParserTest {

    @ParameterizedTest
    @CsvSource({
            "'1.500,00', 1500.00",
            "'1,500.00', 1500.00",
            "'250,5', 250.5",
            "'10.5', 10.5",
            "'1.500', 1500",
            "'100', 100",
            "'10.000,01', 10000.01"
    })
    void formatosSuportados(String raw, String esperado) {
        var v = AmountParser.parse(raw).orElseThrow();
        assertEquals(0, v.compareTo(new BigDecimal(esperado)), raw + " -> " + v);
    }

    @Test
    void dataNaoViraNegativo() {
        var values = AmountParser.parseAll("vencimento 2026-12-01");
        assertTrue(values.stream().noneMatch(v -> v.signum() < 0));
    }

    @Test
    void sinalNegativoColadoAoNumero() {
        var values = AmountParser.parseAll("pagar R$ -200");
        assertTrue(values.stream().anyMatch(v -> v.signum() < 0));
    }
}
