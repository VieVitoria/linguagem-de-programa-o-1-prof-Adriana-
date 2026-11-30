package dio.budgeting.domain;

import java.util.UUID;

/** Identificador fortemente tipado, para não confundir com outros UUIDs. */
public record TransactionId(UUID value) {

    public static TransactionId generate() {
        return new TransactionId(UUID.randomUUID());
    }
}
