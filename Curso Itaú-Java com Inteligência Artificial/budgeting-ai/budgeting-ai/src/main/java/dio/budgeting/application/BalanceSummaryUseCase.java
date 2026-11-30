package dio.budgeting.application;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;

/**
 * MELHORIA: nova consulta financeira (saldo + gastos por categoria no período).
 * Vira uma ferramenta (@Tool) para a IA e um endpoint REST.
 */
@Service
public class BalanceSummaryUseCase {

    private final TransactionRepository repository;

    public BalanceSummaryUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    public BalanceSummary execute(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new InvalidTransactionException("Período inválido: a data inicial deve ser anterior ou igual à final.");
        }

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        Map<String, BigDecimal> byCategory = new LinkedHashMap<>();

        for (Transaction t : repository.findByPeriod(from, to)) {
            if (t.type() == TransactionType.INCOME) {
                income = income.add(t.amount());
            } else {
                expense = expense.add(t.amount());
                byCategory.merge(t.category(), t.amount(), BigDecimal::add);
            }
        }

        return new BalanceSummary(from, to, income, expense, income.subtract(expense), byCategory);
    }
}
