package dio.budgeting;

import java.time.Clock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BudgetingApplication {

    public static void main(String[] args) {
        SpringApplication.run(BudgetingApplication.class, args);
    }

    /** Relógio injetável: facilita testar regras que dependem da data de hoje. */
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}
