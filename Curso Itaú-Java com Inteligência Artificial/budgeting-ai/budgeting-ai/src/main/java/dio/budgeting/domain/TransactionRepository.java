package dio.budgeting.domain;

import java.time.LocalDate;
import java.util.List;

/** Contrato do domínio. A implementação (JPA) fica na camada de infraestrutura. */
public interface TransactionRepository {

    Transaction save(Transaction transaction);

    /** Transações com data entre from e to (inclusive), da mais antiga para a mais nova. */
    List<Transaction> findByPeriod(LocalDate from, LocalDate to);
}
