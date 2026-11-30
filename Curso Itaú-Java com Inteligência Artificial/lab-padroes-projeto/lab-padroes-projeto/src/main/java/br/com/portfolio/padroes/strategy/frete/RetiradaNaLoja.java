package br.com.portfolio.padroes.strategy.frete;

import java.math.BigDecimal;

import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.util.Dinheiro;

public class RetiradaNaLoja implements CalculoFrete {

    @Override
    public BigDecimal calcular(Pedido pedido) {
        return Dinheiro.de("0");
    }

    @Override
    public String descricao() {
        return "Retirada na loja";
    }
}
