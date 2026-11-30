package br.com.portfolio.padroes.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Estoque em memória (substitui um repositório/banco de dados neste exemplo). */
public class Estoque {

    private final Map<String, Integer> saldos = new HashMap<>();

    public void repor(String produto, int quantidade) {
        saldos.merge(produto, quantidade, Integer::sum);
    }

    public int saldoDe(String produto) {
        return saldos.getOrDefault(produto, 0);
    }

    public boolean temSaldo(String produto, int quantidade) {
        return saldoDe(produto) >= quantidade;
    }

    public void baixar(List<Item> itens) {
        for (Item item : itens) {
            if (!temSaldo(item.produto(), item.quantidade())) {
                throw new PedidoInvalidoException("Estoque insuficiente para " + item.produto());
            }
        }
        for (Item item : itens) {
            saldos.merge(item.produto(), -item.quantidade(), Integer::sum);
        }
    }

    public void devolver(List<Item> itens) {
        for (Item item : itens) {
            repor(item.produto(), item.quantidade());
        }
    }
}
