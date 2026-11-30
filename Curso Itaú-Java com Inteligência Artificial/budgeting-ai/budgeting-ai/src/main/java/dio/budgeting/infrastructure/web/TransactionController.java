package dio.budgeting.infrastructure.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import dio.budgeting.application.BalanceSummary;
import dio.budgeting.application.BalanceSummaryUseCase;
import dio.budgeting.application.CreateTransactionCommand;
import dio.budgeting.application.CreateTransactionUseCase;
import dio.budgeting.application.ListTransactionsUseCase;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionType;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final CreateTransactionUseCase createTransaction;
    private final ListTransactionsUseCase listTransactions;
    private final BalanceSummaryUseCase balanceSummary;

    public TransactionController(CreateTransactionUseCase createTransaction,
                                 ListTransactionsUseCase listTransactions,
                                 BalanceSummaryUseCase balanceSummary) {
        this.createTransaction = createTransaction;
        this.listTransactions = listTransactions;
        this.balanceSummary = balanceSummary;
    }

    public record CreateTransactionRequest(
            String description, BigDecimal amount, TransactionType type, String category, LocalDate date) {
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Transaction create(@RequestBody CreateTransactionRequest request) {
        return createTransaction.execute(new CreateTransactionCommand(
                request.description(), request.amount(), request.type(), request.category(), request.date()));
    }

    @GetMapping
    public List<Transaction> list(@RequestParam LocalDate from, @RequestParam LocalDate to) {
        return listTransactions.execute(from, to);
    }

    @GetMapping("/summary")
    public BalanceSummary summary(@RequestParam LocalDate from, @RequestParam LocalDate to) {
        return balanceSummary.execute(from, to);
    }
}
