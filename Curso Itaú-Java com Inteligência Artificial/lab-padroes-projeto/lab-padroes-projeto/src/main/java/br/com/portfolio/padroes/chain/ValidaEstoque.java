package br.com.portfolio.padroes.chain;

import br.com.portfolio.padroes.model.Estoque;
import br.com.portfolio.padroes.model.Item;
import br.com.portfolio.padroes.model.Pedido;

public class ValidaEstoque extends ValidadorPedido {

    private final Estoque estoque;

    public ValidaEstoque(Estoque estoque) {
        this.estoque = estoque;
    }

    @Override
    protected void verificar(Pedido pedido) {
        for (Item item : pedido.getItens()) {
            if (!estoque.temSaldo(item.produto(), item.quantidade())) {
                recusar("Estoque insuficiente para '" + item.produto() + "' (pedido: " + item.quantidade()
                        + ", disponível: " + estoque.saldoDe(item.produto()) + ")");
            }
        }
    }
}
