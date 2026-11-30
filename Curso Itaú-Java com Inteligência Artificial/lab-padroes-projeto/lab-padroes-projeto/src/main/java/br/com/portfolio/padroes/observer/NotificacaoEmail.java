package br.com.portfolio.padroes.observer;

import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.model.StatusPedido;
import br.com.portfolio.padroes.singleton.Configuracao;

public class NotificacaoEmail implements ObservadorDePedido {

    @Override
    public void aoMudarStatus(Pedido pedido, StatusPedido statusAnterior) {
        System.out.printf("   [EMAIL] %s -> %s: seu pedido #%d agora está %s%n",
                Configuracao.getInstance().getNomeLoja(), pedido.getCliente().email(),
                pedido.getId(), pedido.getStatus());
    }
}
