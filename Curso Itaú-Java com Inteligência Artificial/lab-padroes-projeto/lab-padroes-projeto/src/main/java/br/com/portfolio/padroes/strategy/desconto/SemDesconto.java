package br.com.portfolio.padroes.strategy.desconto;

import java.math.BigDecimal;

import br.com.portfolio.padroes.util.Dinheiro;

/** Null Object: evita ifs "se tem cupom" espalhados pelo código. */
public class SemDesconto implements PoliticaDesconto {

    @Override
    public BigDecimal calcular(BigDecimal subtotal) {
        return Dinheiro.de("0");
    }

    @Override
    public String descricao() {
        return "Sem desconto";
    }
}
