package dio.budgeting.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionId;
import dio.budgeting.domain.TransactionType;

class BalanceSummaryUseCaseTest {

    private Transaction tx(String amount, TransactionType type, String category, LocalDate date) {
        return new Transaction(TransactionId.generate(), "x", new BigDecimal(amount), type, category, date);
    }

    @Test
    void calculatesBalanceAndExpensesByCategory() {
        InMemoryTransactionRepository repository = new InMemoryTransactionRepository();
        repository.save(tx("3000.00", TransactionType.INCOME, "Salário", LocalDate.of(2026, 11, 5)));
        repository.save(tx("100.00", TransactionType.EXPENSE, "Alimentação", LocalDate.of(2026, 11, 6)));
        repository.save(tx("50.00", TransactionType.EXPENSE, "Alimentação", LocalDate.of(2026, 11, 7)));
        repository.save(tx("30.00", TransactionType.EXPENSE, "Transporte", LocalDate.of(2026, 11, 8)));
        // fora do período: não deve entrar
        repository.save(tx("999.00", TransactionType.EXPENSE, "Lazer", LocalDate.of(2026, 10, 1)));

        BalanceSummary s = new BalanceSummaryUseCase(repository)
                .execute(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

        assertEquals(new BigDecimal("3000.00"), s.totalIncome());
        assertEquals(new BigDecimal("180.00"), s.totalExpense());
        assertEquals(new BigDecimal("2820.00"), s.balance());
        assertEquals(new BigDecimal("150.00"), s.expenseByCategory().get("Alimentação"));
        assertEquals(new BigDecimal("30.00"), s.expenseByCategory().get("Transporte"));
    }

    @Test
    void rejectsInvertedPeriod() {
        BalanceSummaryUseCase useCase = new BalanceSummaryUseCase(new InMemoryTransactionRepository());
        assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 1)));
    }
}
