package br.com.portfolio.padroes.strategy.frete;

import java.math.BigDecimal;

import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.singleton.Configuracao;
import br.com.portfolio.padroes.util.Dinheiro;

/** R$ 15,00 + R$ 0,50 por unidade. Grátis acima do valor definido na Configuracao. */
public class FreteEconomico implements CalculoFrete {

    private static final BigDecimal BASE = Dinheiro.de("15.00");
    private static final BigDecimal POR_UNIDADE = Dinheiro.de("0.50");

    @Override
    public BigDecimal calcular(Pedido pedido) {
        if (pedido.subtotal().compareTo(Configuracao.getInstance().getFreteGratisAcima()) >= 0) {
            return Dinheiro.de("0");
        }
        return Dinheiro.arredondar(BASE.add(POR_UNIDADE.multiply(BigDecimal.valueOf(pedido.quantidadeTotal()))));
    }

    @Override
    public String descricao() {
        return "Frete econômico";
    }
}
