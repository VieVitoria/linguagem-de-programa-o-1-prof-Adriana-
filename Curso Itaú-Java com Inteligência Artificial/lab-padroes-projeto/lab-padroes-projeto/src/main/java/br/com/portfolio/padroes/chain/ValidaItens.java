package br.com.portfolio.padroes.chain;

import br.com.portfolio.padroes.model.Pedido;

public class ValidaItens extends ValidadorPedido {

    @Override
    protected void verificar(Pedido pedido) {
        if (pedido.getItens().isEmpty()) {
            recusar("O pedido não possui itens");
        }
    }
}
