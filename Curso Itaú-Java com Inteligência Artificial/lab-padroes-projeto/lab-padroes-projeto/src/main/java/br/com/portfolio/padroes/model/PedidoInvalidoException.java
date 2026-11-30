package br.com.portfolio.padroes.model;

/** Lançada quando um pedido (ou dado usado para montá-lo) não é válido. */
public class PedidoInvalidoException extends RuntimeException {

    public PedidoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
