package br.com.portfolio.padroes.strategy.desconto;

import java.math.BigDecimal;
import java.math.RoundingMode;

import br.com.portfolio.padroes.util.Dinheiro;

public class DescontoPercentual implements PoliticaDesconto {

    private final BigDecimal percentual;

    public DescontoPercentual(int percentual) {
        if (percentual <= 0 || percentual > 100) {
            throw new IllegalArgumentException("Percentual deve estar entre 1 e 100");
        }
        this.percentual = BigDecimal.valueOf(percentual);
    }

    @Override
    public BigDecimal calcular(BigDecimal subtotal) {
        return Dinheiro.arredondar(
                subtotal.multiply(percentual).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
    }

    @Override
    public String descricao() {
        return "Desconto de " + percentual + "%";
    }
}
