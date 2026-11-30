package br.com.portfolio.padroes.observer;

import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.model.StatusPedido;

/** Envia SMS apenas nos marcos importantes (pago, enviado, cancelado). */
public class NotificacaoSms implements ObservadorDePedido {

    @Override
    public void aoMudarStatus(Pedido pedido, StatusPedido statusAnterior) {
        switch (pedido.getStatus()) {
            case PAGO, ENVIADO, CANCELADO -> System.out.printf("   [SMS]   %s: pedido #%d %s%n",
                    pedido.getCliente().telefone(), pedido.getId(), pedido.getStatus());
            default -> {
                // demais status não geram SMS
            }
        }
    }
}
