package br.com.portfolio.padroes.observer;

import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.model.StatusPedido;

/** PADRÃO: OBSERVER. Interessados em mudanças de status implementam esta interface. */
@FunctionalInterface
public interface ObservadorDePedido {

    void aoMudarStatus(Pedido pedido, StatusPedido statusAnterior);
}
