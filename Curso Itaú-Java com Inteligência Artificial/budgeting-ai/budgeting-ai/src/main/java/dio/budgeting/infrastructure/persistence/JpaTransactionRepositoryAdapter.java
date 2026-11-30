package dio.budgeting.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Repository;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;

@Repository
class JpaTransactionRepositoryAdapter implements TransactionRepository {

    private final SpringDataTransactionRepository jpa;

    JpaTransactionRepositoryAdapter(SpringDataTransactionRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Transaction save(Transaction transaction) {
        return jpa.save(TransactionEntity.fromDomain(transaction)).toDomain();
    }

    @Override
    public List<Transaction> findByPeriod(LocalDate from, LocalDate to) {
        return jpa.findByDateBetweenOrderByDateAsc(from, to).stream()
                .map(TransactionEntity::toDomain)
                .toList();
    }
}
