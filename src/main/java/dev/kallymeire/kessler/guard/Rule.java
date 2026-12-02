package dev.kallymeire.kessler.guard;

import dev.kallymeire.kessler.domain.ActionType;
import dev.kallymeire.kessler.domain.ProposedAction;
import java.util.List;

/**
 * Regra formal da guarda. Contrato: função <b>total</b> e <b>determinística</b> sobre
 * {@link ProposedAction} e devolve ao menos um {@link Finding}. Regras não têm efeitos colaterais
 * e não acessam rede, relógio ou aleatoriedade (ver especificação formal, propriedade P5).
 */
public interface Rule {

    String id();

    ActionType appliesTo();

    List<Finding> evaluate(ProposedAction action);
}
