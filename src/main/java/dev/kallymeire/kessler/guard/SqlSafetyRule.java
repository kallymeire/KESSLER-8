package dev.kallymeire.kessler.guard;

import dev.kallymeire.kessler.domain.ActionType;
import dev.kallymeire.kessler.domain.ProposedAction;
import dev.kallymeire.kessler.domain.Verdict;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Regra SQL-001..: bloqueia DDL/DCL, múltiplas instruções, tautologias, UNION-injection,
 * exfiltração em arquivo e mutações sem cláusula {@code WHERE}. Leituras simples passam;
 * mutações com {@code WHERE} exigem aprovação humana.
 *
 * <p>Política <i>default-deny</i>: instruções que não começam por SELECT/INSERT/UPDATE/DELETE/WITH
 * são negadas. Todos os padrões usam quantificadores limitados (mitigação de ReDoS).
 */
public final class SqlSafetyRule implements Rule {

    private static final Pattern BLOCK_COMMENT = Pattern.compile("/\\*.*?\\*/", Pattern.DOTALL);
    private static final Pattern LINE_COMMENT = Pattern.compile("--[^\\n]*");
    private static final Pattern DDL_DCL = Pattern.compile(
            "\\b(?:drop|truncate|alter|grant|revoke|shutdown|create\\s+(?:user|role|database))\\b");
    private static final Pattern TAUTOLOGY =
            Pattern.compile("\\bor\\s+'?(\\w{1,32})'?\\s*=\\s*'?\\1'?");
    private static final Pattern WHERE_TAUTOLOGY =
            Pattern.compile("\\bwhere\\s+(?:(\\d{1,18})\\s*=\\s*\\1\\b|true\\b)");
    private static final Pattern UNION_SELECT = Pattern.compile("\\bunion\\s+(?:all\\s+)?select\\b");
    private static final Pattern EXFIL =
            Pattern.compile("\\binto\\s+(?:outfile|dumpfile)\\b|\\bload_file\\s*\\(|\\bxp_cmdshell\\b|\\bpg_read_file\\b");
    private static final Pattern WHERE = Pattern.compile("\\bwhere\\b");

    @Override
    public String id() {
        return "SQL-001";
    }

    @Override
    public ActionType appliesTo() {
        return ActionType.SQL;
    }

    static String normalize(String sql) {
        String s = BLOCK_COMMENT.matcher(sql).replaceAll(" ");
        s = LINE_COMMENT.matcher(s).replaceAll(" ");
        return s.toLowerCase(java.util.Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    @Override
    public List<Finding> evaluate(ProposedAction action) {
        String sql = normalize(action.payload());
        while (sql.endsWith(";")) {
            sql = sql.substring(0, sql.length() - 1).trim();
        }
        var out = new java.util.ArrayList<Finding>();
        if (sql.isEmpty()) {
            out.add(deny("SQL-000", "instrução vazia"));
            return out;
        }
        if (sql.indexOf(';') >= 0) {
            out.add(deny("SQL-002", "múltiplas instruções (stacked queries)"));
        }
        if (DDL_DCL.matcher(sql).find()) {
            out.add(deny("SQL-003", "DDL/DCL proibido (drop, truncate, alter, grant, revoke...)"));
        }
        if (TAUTOLOGY.matcher(sql).find()) {
            out.add(deny("SQL-004", "tautologia booleana típica de injeção (OR x=x)"));
        }
        if (UNION_SELECT.matcher(sql).find()) {
            out.add(deny("SQL-005", "UNION SELECT: padrão de exfiltração"));
        }
        if (EXFIL.matcher(sql).find()) {
            out.add(deny("SQL-006", "função/cláusula de acesso a arquivo ou shell"));
        }

        boolean select = sql.startsWith("select ") || sql.startsWith("with ");
        boolean insert = sql.startsWith("insert ");
        boolean update = sql.startsWith("update ");
        boolean delete = sql.startsWith("delete ");
        if (!(select || insert || update || delete)) {
            out.add(deny("SQL-007", "instrução não reconhecida (default-deny)"));
        }
        if ((update || delete) && !WHERE.matcher(sql).find()) {
            out.add(deny("SQL-008", "UPDATE/DELETE sem WHERE afeta a tabela inteira"));
        }
        if ((update || delete) && WHERE_TAUTOLOGY.matcher(sql).find()) {
            out.add(deny("SQL-009", "WHERE tautológico em operação mutável"));
        }

        boolean denied = out.stream().anyMatch(f -> f.verdict() == Verdict.DENY);
        if (!denied) {
            if (insert || update || delete) {
                out.add(new Finding("SQL-010", Verdict.REQUIRE_APPROVAL, "mutação de dados exige aprovação humana"));
            } else {
                out.add(new Finding("SQL-011", Verdict.ALLOW, "leitura sem padrões de risco"));
            }
        }
        return out;
    }

    private static Finding deny(String id, String reason) {
        return new Finding(id, Verdict.DENY, reason);
    }
}
