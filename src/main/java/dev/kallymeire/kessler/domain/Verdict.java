package dev.kallymeire.kessler.domain;

/**
 * Veredito da guarda. Forma um <i>reticulado totalmente ordenado</i>:
 * {@code ALLOW ⊑ REQUIRE_APPROVAL ⊑ DENY}, com junção ({@link #join}) = máximo.
 * Ver {@code docs/FORMAL_SPECIFICATION.md}, definição 3.
 */
public enum Verdict {
    ALLOW,
    REQUIRE_APPROVAL,
    DENY;

    /** Junção (supremo) no reticulado de vereditos. */
    public static Verdict join(Verdict a, Verdict b) {
        return a.compareTo(b) >= 0 ? a : b;
    }
}
