package br.com.portfolio.padroes.observer;

import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.model.StatusPedido;

public class AuditoriaLog implements ObservadorDePedido {

    @Override
    public void aoMudarStatus(Pedido pedido, StatusPedido statusAnterior) {
        System.out.printf("   [AUDIT] pedido #%d: %s -> %s%n", pedido.getId(), statusAnterior, pedido.getStatus());
    }
}
