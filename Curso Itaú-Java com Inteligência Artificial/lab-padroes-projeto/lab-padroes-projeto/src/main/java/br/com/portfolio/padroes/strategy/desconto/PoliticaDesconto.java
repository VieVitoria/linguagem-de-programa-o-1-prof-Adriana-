package br.com.portfolio.padroes.strategy.desconto;

import java.math.BigDecimal;

/**
 * PADRÃO: STRATEGY (família de algoritmos de desconto).
 * Devolve o VALOR do desconto (nunca maior que o subtotal).
 */
public interface PoliticaDesconto {

    BigDecimal calcular(BigDecimal subtotal);

    String descricao();
}
