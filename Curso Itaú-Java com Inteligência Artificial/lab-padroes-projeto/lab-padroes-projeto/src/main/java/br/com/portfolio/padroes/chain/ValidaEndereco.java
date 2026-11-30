package br.com.portfolio.padroes.chain;

import br.com.portfolio.padroes.model.Endereco;
import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.model.TipoFrete;

/** Exige CEP com 8 dígitos, exceto quando o cliente retira na loja. */
public class ValidaEndereco extends ValidadorPedido {

    @Override
    protected void verificar(Pedido pedido) {
        if (pedido.getTipoFrete() == TipoFrete.RETIRADA) {
            return;
        }
        Endereco endereco = pedido.getCliente().endereco();
        if (endereco == null || endereco.cep() == null || !endereco.cep().matches("\\d{8}")) {
            recusar("CEP inválido: informe 8 dígitos para entrega");
        }
    }
}
