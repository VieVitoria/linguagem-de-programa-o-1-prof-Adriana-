package dio.budgeting.infrastructure.ai;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class AiConfig {

    @Bean
    ChatClient chatClient(ChatModel chatModel, BudgetingTools tools, Clock clock) {
        return ChatClient.builder(chatModel)
                .defaultSystem("""
                        Você é um assistente de orçamento pessoal. Responda sempre em português do Brasil,
                        de forma curta e clara, pois a resposta será lida em voz alta.
                        Use as ferramentas disponíveis para registrar ou consultar transações.
                        Nunca invente valores: se faltar informação essencial (como o valor), pergunte ao usuário.
                        Se uma ferramenta retornar um erro, explique o motivo ao usuário com suas palavras.
                        Data de hoje: %s.
                        """.formatted(LocalDate.now(clock)))
                .defaultTools(tools)
                .build();
    }
}
