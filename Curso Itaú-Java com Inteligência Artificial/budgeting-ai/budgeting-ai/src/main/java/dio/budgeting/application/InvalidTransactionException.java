package dio.budgeting.application;

/** Erro de regra de negócio. A mensagem é clara o bastante para ser mostrada ao usuário. */
public class InvalidTransactionException extends RuntimeException {

    public InvalidTransactionException(String message) {
        super(message);
    }
}
