package br.com.portfolio.padroes;

import java.util.List;

import br.com.portfolio.padroes.facade.LojaFacade;
import br.com.portfolio.padroes.model.Cliente;
import br.com.portfolio.padroes.model.Endereco;
import br.com.portfolio.padroes.model.Estoque;
import br.com.portfolio.padroes.model.FormaPagamento;
import br.com.portfolio.padroes.model.Item;
import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.model.PedidoInvalidoException;
import br.com.portfolio.padroes.model.TipoFrete;
import br.com.portfolio.padroes.singleton.Configuracao;
import br.com.portfolio.padroes.util.Dinheiro;

public class Main {

    public static void main(String[] args) {
        Estoque estoque = new Estoque();
        estoque.repor("Teclado Mecanico", 5);
        estoque.repor("Mouse", 10);
        estoque.repor("Cabo USB", 20);
        estoque.repor("Monitor", 1);

        LojaFacade loja = new LojaFacade(estoque);

        Cliente ana = new Cliente("Ana Souza", "ana@email.com", "(11) 99999-0001",
                new Endereco("Rua das Flores, 100", "São Paulo", "SP", "01001000"));
        Cliente bruno = new Cliente("Bruno Lima", "bruno@email.com", "(21) 98888-0002",
                new Endereco("Av. Central, 50", "Rio de Janeiro", "RJ", "123"));

        System.out.println("=== SINGLETON: mesma instância em toda a aplicação ===");
        System.out.println("   mesma instância? " + (Configuracao.getInstance() == Configuracao.getInstance()));
        System.out.println("   frete grátis acima de " + Dinheiro.formatar(Configuracao.getInstance().getFreteGratisAcima()));

        titulo("1) Pedido válido: frete EXPRESSO + cupom PROMO10 (Strategy + Factory + Builder + Observer)");
        Pedido p1 = loja.realizarPedido(ana,
                List.of(new Item("Teclado Mecanico", 1, Dinheiro.de("250.00")),
                        new Item("Mouse", 2, Dinheiro.de("80.00"))),
                TipoFrete.EXPRESSO, "PROMO10", FormaPagamento.PIX);
        System.out.println("   " + p1.resumo());

        titulo("2) Mesmo carrinho com frete ECONÔMICO: fica grátis acima de R$ 300 (Strategy)");
        Pedido p2 = loja.realizarPedido(ana,
                List.of(new Item("Teclado Mecanico", 1, Dinheiro.de("250.00")),
                        new Item("Mouse", 1, Dinheiro.de("80.00"))),
                TipoFrete.ECONOMICO, null, FormaPagamento.CARTAO);
        System.out.println("   " + p2.resumo());

        titulo("3) Estoque insuficiente: a cadeia de validação recusa (Chain of Responsibility)");
        tentar(loja, ana, List.of(new Item("Monitor", 3, Dinheiro.de("900.00"))),
                TipoFrete.ECONOMICO, null, FormaPagamento.CARTAO);

        titulo("4) CEP inválido para entrega (Chain of Responsibility)");
        tentar(loja, bruno, List.of(new Item("Cabo USB", 1, Dinheiro.de("19.90"))),
                TipoFrete.ECONOMICO, null, FormaPagamento.PIX);

        titulo("5) Boleto abaixo do mínimo (Chain of Responsibility)");
        tentar(loja, ana, List.of(new Item("Cabo USB", 1, Dinheiro.de("19.90"))),
                TipoFrete.RETIRADA, null, FormaPagamento.BOLETO);

        titulo("6) Cupom inexistente");
        tentar(loja, ana, List.of(new Item("Cabo USB", 1, Dinheiro.de("19.90"))),
                TipoFrete.RETIRADA, "NAOEXISTE", FormaPagamento.PIX);

        titulo("7) Retirada na loja + VALE20 (sem exigir CEP)");
        Pedido p7 = loja.realizarPedido(bruno,
                List.of(new Item("Cabo USB", 2, Dinheiro.de("19.90"))),
                TipoFrete.RETIRADA, "VALE20", FormaPagamento.PIX);
        System.out.println("   " + p7.resumo());

        titulo("8) Ciclo de vida: enviar um pedido e cancelar outro (Facade + Observer)");
        loja.enviar(p1);
        System.out.println("   saldo de Teclado antes de cancelar p2: " + estoque.saldoDe("Teclado Mecanico"));
        loja.cancelar(p2);
        System.out.println("   saldo de Teclado depois de cancelar p2: " + estoque.saldoDe("Teclado Mecanico"));

        try {
            loja.cancelar(p1);
        } catch (IllegalStateException e) {
            System.out.println("   Não permitido: " + e.getMessage());
        }
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }

    private static void tentar(LojaFacade loja, Cliente cliente, List<Item> itens, TipoFrete frete,
                               String cupom, FormaPagamento pagamento) {
        try {
            loja.realizarPedido(cliente, itens, frete, cupom, pagamento);
        } catch (PedidoInvalidoException e) {
            System.out.println("   RECUSADO: " + e.getMessage());
        }
    }
}
