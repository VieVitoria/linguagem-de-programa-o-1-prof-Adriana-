package br.com.portfolio.padroes.factory;

import br.com.portfolio.padroes.model.TipoFrete;
import br.com.portfolio.padroes.strategy.frete.CalculoFrete;
import br.com.portfolio.padroes.strategy.frete.FreteEconomico;
import br.com.portfolio.padroes.strategy.frete.FreteExpresso;
import br.com.portfolio.padroes.strategy.frete.RetiradaNaLoja;

/**
 * PADRÃO: FACTORY (Simple Factory / Factory Method estático).
 * Centraliza a escolha da Strategy de frete a partir do enum TipoFrete.
 */
public final class FreteFactory {

    private FreteFactory() {
    }

    public static CalculoFrete criar(TipoFrete tipo) {
        return switch (tipo) {
            case ECONOMICO -> new FreteEconomico();
            case EXPRESSO -> new FreteExpresso();
            case RETIRADA -> new RetiradaNaLoja();
        };
    }
}
