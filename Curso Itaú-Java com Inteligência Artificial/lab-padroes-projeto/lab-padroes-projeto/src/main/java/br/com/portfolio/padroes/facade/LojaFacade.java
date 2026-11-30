package br.com.portfolio.padroes.facade;

import java.util.List;

import br.com.portfolio.padroes.chain.ValidaEndereco;
import br.com.portfolio.padroes.chain.ValidaEstoque;
import br.com.portfolio.padroes.chain.ValidaItens;
import br.com.portfolio.padroes.chain.ValidaPagamento;
import br.com.portfolio.padroes.chain.ValidadorPedido;
import br.com.portfolio.padroes.model.Cliente;
import br.com.portfolio.padroes.model.Estoque;
import br.com.portfolio.padroes.model.FormaPagamento;
import br.com.portfolio.padroes.model.Item;
import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.model.PedidoInvalidoException;
import br.com.portfolio.padroes.model.StatusPedido;
import br.com.portfolio.padroes.model.TipoFrete;
import br.com.portfolio.padroes.observer.AuditoriaLog;
import br.com.portfolio.padroes.observer.NotificacaoEmail;
import br.com.portfolio.padroes.observer.NotificacaoSms;
import br.com.portfolio.padroes.observer.ObservadorDePedido;
import br.com.portfolio.padroes.observer.PublicadorDePedidos;

/**
 * PADRÃO: FACADE.
 *
 * Esconde a orquestração de Builder + Chain of Responsibility + Strategy +
 * Observer atrás de três operações simples: realizarPedido, enviar e cancelar.
 * Quem usa a loja (Main, uma API REST, um teste) não precisa conhecer as peças internas.
 */
public class LojaFacade {

    private final Estoque estoque;
    private final ValidadorPedido validacao;
    private final PublicadorDePedidos publicador = new PublicadorDePedidos();

    public LojaFacade(Estoque estoque) {
        this.estoque = estoque;
        this.validacao = ValidadorPedido.cadeia(
                new ValidaItens(),
                new ValidaEstoque(estoque),
                new ValidaEndereco(),
                new ValidaPagamento());
        publicador.adicionar(new AuditoriaLog());
        publicador.adicionar(new NotificacaoEmail());
        publicador.adicionar(new NotificacaoSms());
    }

    public void adicionarObservador(ObservadorDePedido observador) {
        publicador.adicionar(observador);
    }

    public Pedido realizarPedido(Cliente cliente, List<Item> itens, TipoFrete frete,
                                 String cupom, FormaPagamento pagamento) {
        Pedido pedido = Pedido.builder()
                .cliente(cliente)
                .itens(itens)
                .tipoFrete(frete)
                .cupom(cupom)
                .formaPagamento(pagamento)
                .build();

        try {
            validacao.validar(pedido);
        } catch (PedidoInvalidoException e) {
            publicador.mudarStatus(pedido, StatusPedido.REJEITADO);
            throw e;
        }

        estoque.baixar(pedido.getItens());
        publicador.mudarStatus(pedido, StatusPedido.VALIDADO);
        publicador.mudarStatus(pedido, StatusPedido.PAGO); // pagamento simulado
        return pedido;
    }

    public void enviar(Pedido pedido) {
        if (pedido.getStatus() != StatusPedido.PAGO) {
            throw new IllegalStateException("Só é possível enviar pedidos pagos (status atual: " + pedido.getStatus() + ")");
        }
        publicador.mudarStatus(pedido, StatusPedido.ENVIADO);
    }

    public void cancelar(Pedido pedido) {
        StatusPedido atual = pedido.getStatus();
        if (atual == StatusPedido.ENVIADO || atual == StatusPedido.CANCELADO || atual == StatusPedido.REJEITADO) {
            throw new IllegalStateException("Pedido no status " + atual + " não pode ser cancelado");
        }
        if (atual == StatusPedido.VALIDADO || atual == StatusPedido.PAGO) {
            estoque.devolver(pedido.getItens());
        }
        publicador.mudarStatus(pedido, StatusPedido.CANCELADO);
    }
}
