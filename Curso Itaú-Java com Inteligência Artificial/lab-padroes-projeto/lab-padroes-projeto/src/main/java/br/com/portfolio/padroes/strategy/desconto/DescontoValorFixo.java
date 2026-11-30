package br.com.portfolio.padroes.strategy.desconto;

import java.math.BigDecimal;

import br.com.portfolio.padroes.util.Dinheiro;

public class DescontoValorFixo implements PoliticaDesconto {

    private final BigDecimal valor;

    public DescontoValorFixo(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("Valor do desconto deve ser positivo");
        }
        this.valor = Dinheiro.arredondar(valor);
    }

    @Override
    public BigDecimal calcular(BigDecimal subtotal) {
        return valor.min(subtotal);
    }

    @Override
    public String descricao() {
        return "Desconto de " + Dinheiro.formatar(valor);
    }
}
