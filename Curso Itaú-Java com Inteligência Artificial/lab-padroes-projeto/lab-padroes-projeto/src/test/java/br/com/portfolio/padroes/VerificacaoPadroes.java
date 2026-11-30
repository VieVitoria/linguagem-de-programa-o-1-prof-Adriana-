package br.com.portfolio.padroes;

import java.util.ArrayList;
import java.util.List;

import br.com.portfolio.padroes.facade.LojaFacade;
import br.com.portfolio.padroes.model.Cliente;
import br.com.portfolio.padroes.model.Endereco;
import br.com.portfolio.padroes.model.Estoque;
import br.com.portfolio.padroes.model.FormaPagamento;
import br.com.portfolio.padroes.model.Item;
import br.com.portfolio.padroes.model.Pedido;
import br.com.portfolio.padroes.model.PedidoInvalidoException;
import br.com.portfolio.padroes.model.StatusPedido;
import br.com.portfolio.padroes.model.TipoFrete;
import br.com.portfolio.padroes.singleton.Configuracao;
import br.com.portfolio.padroes.util.Dinheiro;

/**
 * Verificações automáticas sem dependências externas (roda só com o JDK).
 * Sai com código 1 se alguma verificação falhar.
 *
 * Execução: veja o README (seção "Como executar").
 */
public class VerificacaoPadroes {

    private static int falhas = 0;
    private static int total = 0;

    public static void main(String[] args) {
        Cliente ana = new Cliente("Ana", "ana@email.com", "(11) 90000-0000",
                new Endereco("Rua A, 1", "São Paulo", "SP", "01001000"));
        Cliente semCep = new Cliente("Bia", "bia@email.com", "(11) 91111-1111",
                new Endereco("Rua B, 2", "São Paulo", "SP", "abc"));

        // Singleton
        verificar("Singleton devolve sempre a mesma instância",
                Configuracao.getInstance() == Configuracao.getInstance());

        // Strategy + Factory + Builder: pedido de R$ 410 (250 + 2x80), 3 unidades
        Pedido expresso = Pedido.builder().cliente(ana)
                .item(new Item("Teclado", 1, Dinheiro.de("250.00")))
                .item(new Item("Mouse", 2, Dinheiro.de("80.00")))
                .tipoFrete(TipoFrete.EXPRESSO).cupom("PROMO10").formaPagamento(FormaPagamento.PIX).build();
        verificar("Subtotal = 410,00", expresso.subtotal().compareTo(Dinheiro.de("410.00")) == 0);
        verificar("Desconto PROMO10 = 41,00", expresso.valorDesconto().compareTo(Dinheiro.de("41.00")) == 0);
        verificar("Frete expresso = 30 + 2x3 = 36,00", expresso.valorFrete().compareTo(Dinheiro.de("36.00")) == 0);
        verificar("Total = 405,00", expresso.total().compareTo(Dinheiro.de("405.00")) == 0);

        Pedido economicoGratis = Pedido.builder().cliente(ana)
                .item(new Item("Teclado", 1, Dinheiro.de("250.00")))
                .item(new Item("Mouse", 1, Dinheiro.de("80.00")))
                .tipoFrete(TipoFrete.ECONOMICO).formaPagamento(FormaPagamento.PIX).build();
        verificar("Frete econômico é grátis a partir de R$ 300",
                economicoGratis.valorFrete().signum() == 0);

        Pedido economicoPago = Pedido.builder().cliente(ana)
                .item(new Item("Cabo", 2, Dinheiro.de("19.90")))
                .tipoFrete(TipoFrete.ECONOMICO).formaPagamento(FormaPagamento.PIX).build();
        verificar("Frete econômico = 15 + 0,50x2 = 16,00",
                economicoPago.valorFrete().compareTo(Dinheiro.de("16.00")) == 0);

        Pedido vale = Pedido.builder().cliente(ana)
                .item(new Item("Cabo", 1, Dinheiro.de("10.00")))
                .tipoFrete(TipoFrete.RETIRADA).cupom("VALE20").formaPagamento(FormaPagamento.PIX).build();
        verificar("Desconto fixo nunca passa do subtotal", vale.total().signum() == 0);

        verificar("Cupom inexistente é rejeitado", lancaPedidoInvalido(() ->
                Pedido.builder().cliente(ana).item(new Item("Cabo", 1, Dinheiro.de("10.00")))
                        .cupom("XYZ").formaPagamento(FormaPagamento.PIX).build()));
        verificar("Builder exige cliente", lancaPedidoInvalido(() ->
                Pedido.builder().item(new Item("Cabo", 1, Dinheiro.de("10.00")))
                        .formaPagamento(FormaPagamento.PIX).build()));

        // Chain of Responsibility + Facade + Observer
        Estoque estoque = new Estoque();
        estoque.repor("Teclado", 2);
        estoque.repor("Cabo", 10);
        LojaFacade loja = new LojaFacade(estoque);
        List<String> eventos = new ArrayList<>();
        loja.adicionarObservador((p, anterior) -> eventos.add(anterior + "->" + p.getStatus()));

        Pedido ok = loja.realizarPedido(ana, List.of(new Item("Teclado", 1, Dinheiro.de("250.00"))),
                TipoFrete.ECONOMICO, null, FormaPagamento.PIX);
        verificar("Pedido válido termina PAGO", ok.getStatus() == StatusPedido.PAGO);
        verificar("Estoque foi baixado", estoque.saldoDe("Teclado") == 1);
        verificar("Observer recebeu CRIADO->VALIDADO e VALIDADO->PAGO",
                eventos.equals(List.of("CRIADO->VALIDADO", "VALIDADO->PAGO")));

        verificar("Estoque insuficiente é recusado", lancaPedidoInvalido(() ->
                loja.realizarPedido(ana, List.of(new Item("Teclado", 5, Dinheiro.de("250.00"))),
                        TipoFrete.ECONOMICO, null, FormaPagamento.PIX)));
        verificar("Recusa não mexe no estoque", estoque.saldoDe("Teclado") == 1);
        verificar("Observer foi avisado da rejeição", eventos.contains("CRIADO->REJEITADO"));

        verificar("CEP inválido é recusado", lancaPedidoInvalido(() ->
                loja.realizarPedido(semCep, List.of(new Item("Cabo", 1, Dinheiro.de("19.90"))),
                        TipoFrete.ECONOMICO, null, FormaPagamento.PIX)));
        verificar("Retirada dispensa CEP", !lancaPedidoInvalido(() ->
                loja.realizarPedido(semCep, List.of(new Item("Cabo", 1, Dinheiro.de("19.90"))),
                        TipoFrete.RETIRADA, null, FormaPagamento.PIX)));
        verificar("Boleto abaixo do mínimo é recusado", lancaPedidoInvalido(() ->
                loja.realizarPedido(ana, List.of(new Item("Cabo", 1, Dinheiro.de("19.90"))),
                        TipoFrete.RETIRADA, null, FormaPagamento.BOLETO)));

        // Ciclo de vida
        loja.cancelar(ok);
        verificar("Cancelar devolve o estoque", estoque.saldoDe("Teclado") == 2);
        verificar("Pedido cancelado fica CANCELADO", ok.getStatus() == StatusPedido.CANCELADO);

        Pedido enviado = loja.realizarPedido(ana, List.of(new Item("Cabo", 1, Dinheiro.de("19.90"))),
                TipoFrete.ECONOMICO, null, FormaPagamento.PIX);
        loja.enviar(enviado);
        verificar("Pedido enviado fica ENVIADO", enviado.getStatus() == StatusPedido.ENVIADO);
        verificar("Pedido enviado não pode ser cancelado", lancaEstadoIlegal(() -> loja.cancelar(enviado)));

        System.out.println();
        System.out.println(total + " verificações, " + falhas + " falha(s)");
        if (falhas > 0) {
            System.exit(1);
        }
    }

    private static void verificar(String descricao, boolean condicao) {
        total++;
        if (!condicao) {
            falhas++;
        }
        System.out.println((condicao ? "[OK]    " : "[FALHA] ") + descricao);
    }

    private static boolean lancaPedidoInvalido(Runnable acao) {
        try {
            acao.run();
            return false;
        } catch (PedidoInvalidoException e) {
            return true;
        }
    }

    private static boolean lancaEstadoIlegal(Runnable acao) {
        try {
            acao.run();
            return false;
        } catch (IllegalStateException e) {
            return true;
        }
    }
}
