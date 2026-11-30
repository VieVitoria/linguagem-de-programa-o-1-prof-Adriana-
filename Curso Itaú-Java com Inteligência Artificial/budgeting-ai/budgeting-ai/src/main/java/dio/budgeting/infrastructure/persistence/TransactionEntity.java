package dio.budgeting.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionId;
import dio.budgeting.domain.TransactionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "transactions")
public class TransactionEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String description;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private LocalDate date;

    protected TransactionEntity() {
    }

    static TransactionEntity fromDomain(Transaction t) {
        TransactionEntity e = new TransactionEntity();
        e.id = t.id().value();
        e.description = t.description();
        e.amount = t.amount();
        e.type = t.type();
        e.category = t.category();
        e.date = t.date();
        return e;
    }

    Transaction toDomain() {
        return new Transaction(new TransactionId(id), description, amount, type, category, date);
    }
}
