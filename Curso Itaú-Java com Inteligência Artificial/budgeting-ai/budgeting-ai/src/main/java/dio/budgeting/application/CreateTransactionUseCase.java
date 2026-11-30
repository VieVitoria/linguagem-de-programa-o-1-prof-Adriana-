package dio.budgeting.application;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Service;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionId;
import dio.budgeting.domain.TransactionRepository;

/**
 * MELHORIA: validações antes de salvar.
 * Como REST e IA usam este mesmo caso de uso, as regras valem para os dois caminhos.
 */
@Service
public class CreateTransactionUseCase {

    static final String DEFAULT_CATEGORY = "Outros";
    static final int MAX_DESCRIPTION_LENGTH = 100;

    private final TransactionRepository repository;
    private final Clock clock;

    public CreateTransactionUseCase(TransactionRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Transaction execute(CreateTransactionCommand command) {
        validate(command);

        LocalDate date = command.date() != null ? command.date() : LocalDate.now(clock);
        String category = (command.category() == null || command.category().isBlank())
                ? DEFAULT_CATEGORY
                : command.category().trim();

        Transaction transaction = new Transaction(
                TransactionId.generate(),
                command.description().trim(),
                command.amount(),
                command.type(),
                category,
                date);

        return repository.save(transaction);
    }

    private void validate(CreateTransactionCommand command) {
        if (command.description() == null || command.description().isBlank()) {
            throw new InvalidTransactionException("A descrição da transação é obrigatória.");
        }
        if (command.description().trim().length() > MAX_DESCRIPTION_LENGTH) {
            throw new InvalidTransactionException(
                    "A descrição pode ter no máximo " + MAX_DESCRIPTION_LENGTH + " caracteres.");
        }
        if (command.type() == null) {
            throw new InvalidTransactionException("O tipo deve ser INCOME (receita) ou EXPENSE (despesa).");
        }
        if (command.amount() == null || command.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("O valor da transação deve ser maior que zero.");
        }
        if (command.amount().stripTrailingZeros().scale() > 2) {
            throw new InvalidTransactionException("O valor deve ter no máximo 2 casas decimais.");
        }
        if (command.date() != null && command.date().isAfter(LocalDate.now(clock))) {
            throw new InvalidTransactionException("A data da transação não pode estar no futuro.");
        }
    }
}
