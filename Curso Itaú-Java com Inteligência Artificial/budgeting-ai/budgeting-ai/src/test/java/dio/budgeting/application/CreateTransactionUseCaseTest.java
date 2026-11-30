package dio.budgeting.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionType;

class CreateTransactionUseCaseTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 30);

    private InMemoryTransactionRepository repository;
    private CreateTransactionUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTransactionRepository();
        Clock clock = Clock.fixed(TODAY.atStartOfDay(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
        useCase = new CreateTransactionUseCase(repository, clock);
    }

    private CreateTransactionCommand command(String description, String amount, TransactionType type,
                                             String category, LocalDate date) {
        return new CreateTransactionCommand(description, amount == null ? null : new BigDecimal(amount),
                type, category, date);
    }

    @Test
    void savesValidTransactionWithDefaults() {
        Transaction saved = useCase.execute(command("  Almoço ", "35.50", TransactionType.EXPENSE, null, null));

        assertEquals("Almoço", saved.description());
        assertEquals("Outros", saved.category());
        assertEquals(TODAY, saved.date());
        assertEquals(1, repository.findByPeriod(TODAY, TODAY).size());
    }

    @Test
    void rejectsBlankDescription() {
        assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(command(" ", "10", TransactionType.EXPENSE, null, null)));
    }

    @Test
    void rejectsZeroOrNegativeAmount() {
        assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(command("Café", "0", TransactionType.EXPENSE, null, null)));
        assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(command("Café", "-5", TransactionType.EXPENSE, null, null)));
    }

    @Test
    void rejectsMoreThanTwoDecimalPlaces() {
        assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(command("Café", "10.123", TransactionType.EXPENSE, null, null)));
    }

    @Test
    void rejectsFutureDate() {
        InvalidTransactionException e = assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(command("Café", "10", TransactionType.EXPENSE, null, TODAY.plusDays(1))));
        assertTrue(e.getMessage().contains("futuro"));
    }

    @Test
    void rejectsMissingType() {
        assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(command("Café", "10", null, null, null)));
    }

    @Test
    void doesNotSaveWhenInvalid() {
        assertThrows(InvalidTransactionException.class,
                () -> useCase.execute(command("Café", "-1", TransactionType.EXPENSE, null, null)));
        assertTrue(repository.findByPeriod(LocalDate.MIN, LocalDate.MAX).isEmpty());
    }
}
