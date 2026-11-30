package br.com.portfolio.padroes.observer;

import java.util.ArrayList;
import java.util.List;

import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.model.StatusPedido;

/**
 * PADRÃO: OBSERVER (Subject). Muda o status do pedido e avisa todos os
 * observadores cadastrados, sem conhecê-los de forma concreta.
 */
public class PublicadorDePedidos {

    private final List<ObservadorDePedido> observadores = new ArrayList<>();

    public void adicionar(ObservadorDePedido observador) {
        observadores.add(observador);
    }

    public void remover(ObservadorDePedido observador) {
        observadores.remove(observador);
    }

    public void mudarStatus(Pedido pedido, StatusPedido novoStatus) {
        StatusPedido anterior = pedido.getStatus();
        pedido.mudarStatus(novoStatus);
        observadores.forEach(o -> o.aoMudarStatus(pedido, anterior));
    }
}
