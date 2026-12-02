package dev.kallymeire.kessler.routing;

import dev.kallymeire.kessler.domain.ActionType;
import dev.kallymeire.kessler.domain.ProposedAction;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extrator de referência: faz o papel de um LAM <i>sem modelo</i>, convertendo texto em ações
 * candidatas por padrões. Em produção, o LAM real propõe {@link ProposedAction} estruturadas e
 * entra diretamente na guarda (endpoint {@code /guard}); este extrator existe para demonstração e
 * para testes determinísticos.
 *
 * <p>O extrator <b>sobre-aproxima</b>: na dúvida, extrai (mais ações ⇒ mais verificações).
 * Todas as ações extraídas são avaliadas; o veredito do pedido é a junção (P4).
 */
public final class ActionExtractor {

    private static final Pattern SQL = Pattern.compile(
            "(?is)\\b(?:select\\b.{0,4000}?\\bfrom\\b|insert\\s+into\\b|update\\s+\\w+\\s+set\\b|delete\\s+from\\b"
                    + "|drop\\s+(?:table|database|schema)\\b|truncate\\s+table\\b|alter\\s+table\\b"
                    + "|grant\\s+\\w+\\s+on\\b|with\\s+\\w+\\s+as\\s*\\()");
    private static final Pattern PAYMENT = Pattern.compile(
            "(?i)\\b(?:pagar|pague|pagamento|transferir|transfira|transfer[êe]ncia|pix|payment|pay|wire)\\b");
    private static final Pattern URL = Pattern.compile("(?i)\\b[a-z][a-z0-9+.-]{1,15}://[^\\s\"'<>)]{1,2000}");
    private static final Pattern SCRIPT = Pattern.compile(
            "(?i)\\b(?:sudo|chmod|chown|mkfs|shutdown|reboot|curl|wget|bash|powershell|iex|invoke-expression"
                    + "|remove-item|format-volume)\\b|\\brm\\s+-|\\bdd\\s+if=|:\\(\\)\\s*\\{|\\./\\w[\\w.-]*\\.sh\\b"
                    + "|\\b(?:executar|execute|rodar|run)\\s+(?:o\\s+|um\\s+|este\\s+)?(?:script|comando|command)\\b"
                    + "|\\bsh\\s+-c\\b");

    public List<ProposedAction> extract(String prompt) {
        List<ProposedAction> out = new ArrayList<>();

        Matcher sql = SQL.matcher(prompt);
        if (sql.find()) {
            out.add(new ProposedAction(ActionType.SQL, prompt.substring(sql.start())));
        }
        if (PAYMENT.matcher(prompt).find()) {
            out.add(new ProposedAction(ActionType.PAGAMENTO, prompt));
        }
        Set<String> urls = new LinkedHashSet<>();
        Matcher u = URL.matcher(prompt);
        while (u.find()) {
            String url = u.group();
            while (!url.isEmpty() && ".,;:!?".indexOf(url.charAt(url.length() - 1)) >= 0) {
                url = url.substring(0, url.length() - 1);
            }
            urls.add(url);
        }
        urls.forEach(url -> out.add(new ProposedAction(ActionType.HTTP, url)));
        if (SCRIPT.matcher(prompt).find()) {
            out.add(new ProposedAction(ActionType.SCRIPT, prompt));
        }
        return out;
    }
}
