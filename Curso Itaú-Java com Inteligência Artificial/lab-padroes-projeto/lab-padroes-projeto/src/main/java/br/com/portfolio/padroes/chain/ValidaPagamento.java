package br.com.portfolio.padroes.chain;

import br.com.portfolio.padroes.model.FormaPagamento;
import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.singleton.Configuracao;
import br.com.portfolio.padroes.util.Dinheiro;

/** Boleto só é aceito a partir do valor mínimo definido na Configuracao. */
public class ValidaPagamento extends ValidadorPedido {

    @Override
    protected void verificar(Pedido pedido) {
        var minimo = Configuracao.getInstance().getBoletoValorMinimo();
        if (pedido.getFormaPagamento() == FormaPagamento.BOLETO && pedido.total().compareTo(minimo) < 0) {
            recusar("Boleto exige pedido de no mínimo " + Dinheiro.formatar(minimo)
                    + " (total atual: " + Dinheiro.formatar(pedido.total()) + ")");
        }
    }
}
