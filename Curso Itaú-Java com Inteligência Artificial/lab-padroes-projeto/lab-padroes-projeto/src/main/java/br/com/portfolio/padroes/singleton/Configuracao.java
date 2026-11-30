package br.com.portfolio.padroes.singleton;

import java.math.BigDecimal;

import br.com.portfolio.padroes.util.Dinheiro;

/**
 * PADRÃO: SINGLETON (Lazy Holder / Bill Pugh).
 *
 * Garante uma única instância das configurações da loja em toda a aplicação.
 * A instância só é criada quando getInstance() é chamado pela primeira vez, e
 * a criação é thread-safe sem precisar de synchronized (garantia da JVM sobre
 * a inicialização de classes internas).
 */
public final class Configuracao {

    private final String nomeLoja = "Loja Padrões";
    private final BigDecimal freteGratisAcima = Dinheiro.de("300.00");
    private final BigDecimal boletoValorMinimo = Dinheiro.de("30.00");

    private Configuracao() {
    }

    private static final class Holder {
        private static final Configuracao INSTANCIA = new Configuracao();
    }

    public static Configuracao getInstance() {
        return Holder.INSTANCIA;
    }

    public String getNomeLoja() {
        return nomeLoja;
    }

    public BigDecimal getFreteGratisAcima() {
        return freteGratisAcima;
    }

    public BigDecimal getBoletoValorMinimo() {
        return boletoValorMinimo;
    }
}
