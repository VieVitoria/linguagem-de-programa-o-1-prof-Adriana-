package dio.budgeting.infrastructure.ai;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import dio.budgeting.application.BalanceSummary;
import dio.budgeting.application.BalanceSummaryUseCase;
import dio.budgeting.application.CreateTransactionCommand;
import dio.budgeting.application.CreateTransactionUseCase;
import dio.budgeting.application.InvalidTransactionException;
import dio.budgeting.application.ListTransactionsUseCase;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionType;

/**
 * Ferramentas que a IA pode chamar. Elas só traduzem texto -> use case:
 * nenhuma regra de negócio mora aqui.
 * Erros de regra voltam como texto, para a IA explicar o problema ao usuário.
 */
@Component
public class BudgetingTools {

    private final CreateTransactionUseCase createTransaction;
    private final ListTransactionsUseCase listTransactions;
    private final BalanceSummaryUseCase balanceSummary;
    private final Clock clock;

    public BudgetingTools(CreateTransactionUseCase createTransaction,
                          ListTransactionsUseCase listTransactions,
                          BalanceSummaryUseCase balanceSummary,
                          Clock clock) {
        this.createTransaction = createTransaction;
        this.listTransactions = listTransactions;
        this.balanceSummary = balanceSummary;
        this.clock = clock;
    }

    @Tool(description = "Registra uma nova transação financeira (receita ou despesa) do usuário.")
    public String createTransaction(
            @ToolParam(description = "Descrição curta, ex.: 'almoço', 'salário'") String description,
            @ToolParam(description = "Valor positivo em reais, ex.: 35.50") BigDecimal amount,
            @ToolParam(description = "INCOME para receita ou EXPENSE para despesa") String type,
            @ToolParam(description = "Categoria, ex.: Alimentação, Transporte. Opcional", required = false) String category,
            @ToolParam(description = "Data no formato yyyy-MM-dd. Se omitida, usa hoje", required = false) String date) {
        try {
            Transaction saved = createTransaction.execute(new CreateTransactionCommand(
                    description, amount, parseType(type), category, parseDate(date, null)));
            return "Transação registrada: " + format(saved);
        } catch (InvalidTransactionException e) {
            return "Não foi possível registrar: " + e.getMessage();
        }
    }

    @Tool(description = "Lista as transações do usuário em um período.")
    public String listTransactions(
            @ToolParam(description = "Data inicial yyyy-MM-dd. Se omitida, primeiro dia do mês atual", required = false) String from,
            @ToolParam(description = "Data final yyyy-MM-dd. Se omitida, hoje", required = false) String to) {
        try {
            LocalDate today = LocalDate.now(clock);
            List<Transaction> list = listTransactions.execute(
                    parseDate(from, today.withDayOfMonth(1)), parseDate(to, today));
            if (list.isEmpty()) {
                return "Nenhuma transação encontrada no período.";
            }
            return list.stream().map(this::format).collect(Collectors.joining("\n"));
        } catch (InvalidTransactionException e) {
            return "Não foi possível consultar: " + e.getMessage();
        }
    }

    @Tool(description = "Mostra o saldo (receitas - despesas) e os gastos por categoria em um período.")
    public String getBalanceSummary(
            @ToolParam(description = "Data inicial yyyy-MM-dd. Se omitida, primeiro dia do mês atual", required = false) String from,
            @ToolParam(description = "Data final yyyy-MM-dd. Se omitida, hoje", required = false) String to) {
        try {
            LocalDate today = LocalDate.now(clock);
            BalanceSummary s = balanceSummary.execute(
                    parseDate(from, today.withDayOfMonth(1)), parseDate(to, today));
            return "Período %s a %s | Receitas: R$ %s | Despesas: R$ %s | Saldo: R$ %s | Despesas por categoria: %s"
                    .formatted(s.from(), s.to(), s.totalIncome(), s.totalExpense(), s.balance(), s.expenseByCategory());
        } catch (InvalidTransactionException e) {
            return "Não foi possível consultar: " + e.getMessage();
        }
    }

    private TransactionType parseType(String type) {
        if (type == null) {
            return null;
        }
        try {
            return TransactionType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidTransactionException("O tipo deve ser INCOME (receita) ou EXPENSE (despesa).");
        }
    }

    private LocalDate parseDate(String value, LocalDate fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidTransactionException("Data inválida: use o formato yyyy-MM-dd.");
        }
    }

    private String format(Transaction t) {
        return "%s | %s | R$ %s | %s | %s".formatted(t.date(), t.type(), t.amount(), t.category(), t.description());
    }
}
