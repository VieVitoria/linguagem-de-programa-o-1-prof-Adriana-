package dio.budgeting.application;

import java.math.BigDecimal;
import java.time.LocalDate;

import dio.budgeting.domain.TransactionType;

public record CreateTransactionCommand(
        String description,
        BigDecimal amount,
        TransactionType type,
        String category,
        LocalDate date) {
}
