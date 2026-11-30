package dio.budgeting.infrastructure.ai;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dio.budgeting.application.BalanceSummaryUseCase;
import dio.budgeting.application.CreateTransactionUseCase;
import dio.budgeting.application.InMemoryTransactionRepository;
import dio.budgeting.application.ListTransactionsUseCase;

/** Testa as tools sem chamar a OpenAI: o que a IA faria é só chamar estes métodos. */
class BudgetingToolsTest {

    private BudgetingTools tools;

    @BeforeEach
    void setUp() {
        InMemoryTransactionRepository repository = new InMemoryTransactionRepository();
        Clock clock = Clock.fixed(LocalDate.of(2026, 11, 30).atStartOfDay(ZoneId.systemDefault()).toInstant(),
                ZoneId.systemDefault());
        tools = new BudgetingTools(
                new CreateTransactionUseCase(repository, clock),
                new ListTransactionsUseCase(repository),
                new BalanceSummaryUseCase(repository),
                clock);
    }

    @Test
    void createsAndListsTransaction() {
        String created = tools.createTransaction("Almoço", new BigDecimal("35.50"), "expense", "Alimentação", null);
        assertTrue(created.startsWith("Transação registrada"));

        String list = tools.listTransactions(null, null);
        assertTrue(list.contains("Almoço"));
    }

    @Test
    void returnsFriendlyErrorInsteadOfThrowing() {
        String result = tools.createTransaction("Café", new BigDecimal("-3"), "EXPENSE", null, null);
        assertTrue(result.startsWith("Não foi possível registrar"));
    }

    @Test
    void rejectsUnknownType() {
        String result = tools.createTransaction("Café", new BigDecimal("3"), "gasto", null, null);
        assertTrue(result.contains("INCOME"));
    }

    @Test
    void summaryDefaultsToCurrentMonth() {
        tools.createTransaction("Salário", new BigDecimal("1000"), "INCOME", "Salário", null);
        tools.createTransaction("Mercado", new BigDecimal("200"), "EXPENSE", "Alimentação", null);

        String summary = tools.getBalanceSummary(null, null);
        assertTrue(summary.contains("Saldo: R$ 800"));
    }
}
