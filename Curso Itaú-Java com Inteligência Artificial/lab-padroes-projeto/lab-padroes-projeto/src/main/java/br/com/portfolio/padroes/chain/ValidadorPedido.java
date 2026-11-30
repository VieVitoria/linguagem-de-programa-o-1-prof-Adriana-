package br.com.portfolio.padroes.chain;

import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.model.PedidoInvalidoException;

/**
 * PADRÃO: CHAIN OF RESPONSIBILITY.
 *
 * Cada elo valida uma regra e repassa o pedido ao próximo. Se algum elo
 * encontrar problema, lança PedidoInvalidoException e a cadeia é interrompida.
 * A ordem dos elos e a quantidade deles podem mudar sem afetar quem usa a cadeia.
 */
public abstract class ValidadorPedido {

    private ValidadorPedido proximo;

    /** Define o próximo elo e o devolve, permitindo encadear de forma fluente. */
    public ValidadorPedido encadear(ValidadorPedido proximo) {
        this.proximo = proximo;
        return proximo;
    }

    /** Monta a cadeia na ordem informada e devolve o primeiro elo. */
    public static ValidadorPedido cadeia(ValidadorPedido primeiro, ValidadorPedido... demais) {
        ValidadorPedido atual = primeiro;
        for (ValidadorPedido v : demais) {
            atual = atual.encadear(v);
        }
        return primeiro;
    }

    public final void validar(Pedido pedido) {
        verificar(pedido);
        if (proximo != null) {
            proximo.validar(pedido);
        }
    }

    protected abstract void verificar(Pedido pedido);

    protected void recusar(String motivo) {
        throw new PedidoInvalidoException(motivo);
    }
}
