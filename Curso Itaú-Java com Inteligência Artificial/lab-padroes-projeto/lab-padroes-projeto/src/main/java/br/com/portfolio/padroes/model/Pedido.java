package br.com.portfolio.padroes.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import br.com.portfolio.padroes.factory.CupomFactory;
import br.com.portfolio.padroes.factory.FreteFactory;
import br.com.portfolio.padroes.strategy.desconto.PoliticaDesconto;
import br.com.portfolio.padroes.strategy.frete.CalculoFrete;
import br.com.portfolio.padroes.util.Dinheiro;

/**
 * Pedido da loja. Compõe duas Strategies (frete e desconto) e é criado
 * exclusivamente pelo {@link Builder} (PADRÃO: BUILDER).
 */
public class Pedido {

    private static final AtomicLong SEQUENCIA = new AtomicLong(1000);

    private final long id;
    private final Cliente cliente;
    private final List<Item> itens;
    private final FormaPagamento formaPagamento;
    private final TipoFrete tipoFrete;
    private final CalculoFrete frete;
    private final PoliticaDesconto desconto;
    private StatusPedido status = StatusPedido.CRIADO;

    private Pedido(Builder b) {
        this.id = SEQUENCIA.incrementAndGet();
        this.cliente = b.cliente;
        this.itens = Collections.unmodifiableList(new ArrayList<>(b.itens));
        this.formaPagamento = b.formaPagamento;
        this.tipoFrete = b.tipoFrete;
        this.frete = FreteFactory.criar(b.tipoFrete);
        this.desconto = CupomFactory.criar(b.cupom);
    }

    public static Builder builder() {
        return new Builder();
    }

    public long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<Item> getItens() {
        return itens;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public TipoFrete getTipoFrete() {
        return tipoFrete;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void mudarStatus(StatusPedido novoStatus) {
        this.status = novoStatus;
    }

    public int quantidadeTotal() {
        return itens.stream().mapToInt(Item::quantidade).sum();
    }

    public BigDecimal subtotal() {
        return itens.stream().map(Item::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal valorDesconto() {
        return desconto.calcular(subtotal());
    }

    public BigDecimal valorFrete() {
        return frete.calcular(this);
    }

    public BigDecimal total() {
        return Dinheiro.arredondar(subtotal().subtract(valorDesconto()).add(valorFrete()));
    }

    public String resumo() {
        return "Pedido #" + id + " | " + itens.size() + " item(ns) | subtotal " + Dinheiro.formatar(subtotal())
                + " | " + desconto.descricao() + " (-" + Dinheiro.formatar(valorDesconto()) + ")"
                + " | " + frete.descricao() + " (+" + Dinheiro.formatar(valorFrete()) + ")"
                + " | TOTAL " + Dinheiro.formatar(total())
                + " | " + formaPagamento + " | " + status;
    }

    /**
     * PADRÃO: BUILDER. Monta o pedido passo a passo com API fluente e valida
     * os campos obrigatórios antes de construir o objeto.
     */
    public static class Builder {

        private Cliente cliente;
        private List<Item> itens = new ArrayList<>();
        private FormaPagamento formaPagamento;
        private TipoFrete tipoFrete = TipoFrete.ECONOMICO;
        private String cupom;

        public Builder cliente(Cliente cliente) {
            this.cliente = cliente;
            return this;
        }

        public Builder itens(List<Item> itens) {
            this.itens = new ArrayList<>(itens);
            return this;
        }

        public Builder item(Item item) {
            this.itens.add(item);
            return this;
        }

        public Builder formaPagamento(FormaPagamento formaPagamento) {
            this.formaPagamento = formaPagamento;
            return this;
        }

        public Builder tipoFrete(TipoFrete tipoFrete) {
            this.tipoFrete = tipoFrete;
            return this;
        }

        public Builder cupom(String cupom) {
            this.cupom = cupom;
            return this;
        }

        public Pedido build() {
            if (cliente == null) {
                throw new PedidoInvalidoException("Cliente é obrigatório");
            }
            if (formaPagamento == null) {
                throw new PedidoInvalidoException("Forma de pagamento é obrigatória");
            }
            if (tipoFrete == null) {
                throw new PedidoInvalidoException("Tipo de frete é obrigatório");
            }
            return new Pedido(this);
        }
    }
}
