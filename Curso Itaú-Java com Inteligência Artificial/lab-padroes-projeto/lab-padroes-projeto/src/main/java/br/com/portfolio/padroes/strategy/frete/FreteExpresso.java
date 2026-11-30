package br.com.portfolio.padroes.strategy.frete;

import java.math.BigDecimal;

import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.util.Dinheiro;

/** R$ 30,00 + R$ 2,00 por unidade. Nunca é grátis. */
public class FreteExpresso implements CalculoFrete {

    private static final BigDecimal BASE = Dinheiro.de("30.00");
    private static final BigDecimal POR_UNIDADE = Dinheiro.de("2.00");

    @Override
    public BigDecimal calcular(Pedido pedido) {
        return Dinheiro.arredondar(BASE.add(POR_UNIDADE.multiply(BigDecimal.valueOf(pedido.quantidadeTotal()))));
    }

    @Override
    public String descricao() {
        return "Frete expresso";
    }
}
