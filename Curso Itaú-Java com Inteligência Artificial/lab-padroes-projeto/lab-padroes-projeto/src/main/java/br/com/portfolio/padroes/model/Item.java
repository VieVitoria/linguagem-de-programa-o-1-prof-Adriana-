package br.com.portfolio.padroes.model;

import java.math.BigDecimal;

public record Item(String produto, int quantidade, BigDecimal precoUnitario) {

    public Item {
        if (produto == null || produto.isBlank()) {
            throw new IllegalArgumentException("Produto é obrigatório");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        if (precoUnitario == null || precoUnitario.signum() < 0) {
            throw new IllegalArgumentException("Preço unitário inválido");
        }
    }

    public BigDecimal subtotal() {
        return precoUnitario.multiply(BigDecimal.valueOf(quantidade));
    }
}
