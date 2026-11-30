package br.com.portfolio.padroes.strategy.frete;

import java.math.BigDecimal;

import br.com.portfolio.padroes.model.Pedido;

/**
 * PADRÃO: STRATEGY (família de algoritmos de frete).
 *
 * Cada implementação encapsula uma regra de cálculo. O Pedido depende apenas
 * desta interface, então novas regras entram sem alterar código existente
 * (princípio Aberto/Fechado).
 */
public interface CalculoFrete {

    BigDecimal calcular(Pedido pedido);

    String descricao();
}
