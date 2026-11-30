package br.com.portfolio.padroes.factory;

import java.util.Locale;

import br.com.portfolio.padroes.model.PedidoInvalidoException;
import br.com.portfolio.padroes.strategy.desconto.DescontoPercentual;
import br.com.portfolio.padroes.strategy.desconto.DescontoValorFixo;
import br.com.portfolio.padroes.strategy.desconto.PoliticaDesconto;
import br.com.portfolio.padroes.strategy.desconto.SemDesconto;
import br.com.portfolio.padroes.util.Dinheiro;

/**
 * PADRÃO: FACTORY. Converte o código do cupom digitado na Strategy de desconto.
 * Cupons disponíveis: PROMO10 (10%), PROMO20 (20%) e VALE20 (R$ 20,00 fixos).
 */
public final class CupomFactory {

    private CupomFactory() {
    }

    public static PoliticaDesconto criar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return new SemDesconto();
        }
        return switch (codigo.trim().toUpperCase(Locale.ROOT)) {
            case "PROMO10" -> new DescontoPercentual(10);
            case "PROMO20" -> new DescontoPercentual(20);
            case "VALE20" -> new DescontoValorFixo(Dinheiro.de("20.00"));
            default -> throw new PedidoInvalidoException("Cupom inválido: " + codigo);
        };
    }
}
