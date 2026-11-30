package dio.budgeting.application;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;

/** Repositório falso só para os testes: sem banco e sem chamar a OpenAI. */
public class InMemoryTransactionRepository implements TransactionRepository {

    private final List<Transaction> data = new ArrayList<>();

    @Override
    public Transaction save(Transaction transaction) {
        data.add(transaction);
        return transaction;
    }

    @Override
    public List<Transaction> findByPeriod(LocalDate from, LocalDate to) {
        return data.stream()
                .filter(t -> !t.date().isBefore(from) && !t.date().isAfter(to))
                .sorted(Comparator.comparing(Transaction::date))
                .toList();
    }
}
