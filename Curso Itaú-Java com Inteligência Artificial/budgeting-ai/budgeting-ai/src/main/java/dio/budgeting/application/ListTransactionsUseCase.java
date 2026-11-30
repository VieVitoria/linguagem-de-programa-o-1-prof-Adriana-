package dio.budgeting.application;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;

@Service
public class ListTransactionsUseCase {

    private final TransactionRepository repository;

    public ListTransactionsUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    public List<Transaction> execute(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new InvalidTransactionException("Período inválido: a data inicial deve ser anterior ou igual à final.");
        }
        return repository.findByPeriod(from, to);
    }
}
