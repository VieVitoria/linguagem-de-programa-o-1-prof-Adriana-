# Budgeting AI — API de orçamento com comandos de voz (Spring Boot + Spring AI)

Projeto do **Desafio de Projeto com Spring AI** (DIO), baseado na trilha
[dio-spring-boot-learning-track / 05-spring-ai](https://github.com/digitalinnovationone/dio-spring-boot-learning-track/blob/main/05-spring-ai/README.md).

## O que o projeto faz

Uma API de orçamento pessoal que entende comandos de voz como *"gastei 35 reais e 50 no almoço"* ou *"qual meu saldo do mês?"*.

Fluxo principal:

1. O cliente envia um arquivo de áudio para `POST /api/ai/voice`.
2. O áudio é transcrito em texto (`TranscriptionModel`).
3. O `ChatClient` entende a intenção e escolhe uma ferramenta (`@Tool`).
4. A ferramenta chama um **caso de uso** da aplicação, que salva ou consulta transações.
5. A resposta final é convertida em áudio MP3 (`TextToSpeechModel`).

Os mesmos casos de uso também são usados pelos endpoints REST, então as regras valem para a IA **e** para a API.

## Melhoria implementada

1. **Validações antes de salvar a transação** (`CreateTransactionUseCase`): descrição obrigatória (máx. 100 caracteres), tipo obrigatório, valor maior que zero com no máximo 2 casas decimais, data não pode estar no futuro, categoria padrão "Outros" e data padrão "hoje".
2. **Nova consulta financeira** (`BalanceSummaryUseCase`): saldo (receitas − despesas) e despesas por categoria em um período. Disponível como tool da IA (`getBalanceSummary`) e como endpoint REST.
3. **Erros amigáveis para a IA**: quando uma regra é violada, a tool devolve a mensagem de erro como texto e a IA explica o motivo ao usuário, em vez de quebrar a conversa.
4. **Endpoint de texto** (`POST /api/ai/text`) para testar a IA e as tools sem precisar enviar áudio.
5. **Testes automatizados** dos casos de uso e das tools, sem chamar a OpenAI.

## Arquitetura

```
src/main/java/dio/budgeting
├── domain           -> Transaction, TransactionId, TransactionType, TransactionRepository (contrato)
├── application      -> casos de uso (criar, listar, resumo) + regras de validação
└── infrastructure
    ├── persistence  -> entidade JPA + adapter do repositório
    ├── web          -> controllers REST + tratamento de erros
    └── ai           -> BudgetingTools (@Tool), ChatClient, fluxo de voz
```

A IA nunca acessa o banco direto: ela só chama tools, e as tools só chamam casos de uso.

## Tecnologias

Java 21, Spring Boot 3.5, Spring AI 1.1 (OpenAI: chat, transcrição e fala), Spring Data JPA, H2, Gradle, JUnit 5.

## Como executar

Pré-requisitos: JDK 21, Gradle (ou o wrapper `./gradlew` do projeto) e uma chave da OpenAI.

```bash
export OPENAI_API_KEY="sua_chave_aqui"     # Windows (PowerShell): $env:OPENAI_API_KEY="sua_chave_aqui"
gradle bootRun                             # ou ./gradlew bootRun
```

A aplicação sobe em `http://localhost:8080`. O console do H2 fica em `/h2-console` (JDBC URL: `jdbc:h2:mem:budgeting`).

> Se o projeto não tiver o wrapper, gere com `gradle wrapper`.

## Como testar o fluxo principal

**1. Testes automatizados (não precisam de chave):**

```bash
gradle test
```

**2. IA por texto (precisa de chave):**

```bash
curl -X POST http://localhost:8080/api/ai/text \
  -H "Content-Type: application/json" \
  -d '{"message": "Gastei 35 reais e 50 no almoço hoje"}'

curl -X POST http://localhost:8080/api/ai/text \
  -H "Content-Type: application/json" \
  -d '{"message": "Qual é o meu saldo deste mês?"}'
```

**3. Fluxo completo com áudio (precisa de chave):**

```bash
curl -X POST http://localhost:8080/api/ai/voice \
  -F "audio=@comando.mp3" \
  --output resposta.mp3
```

**4. REST direto:**

```bash
# criar
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"description":"Salário","amount":3000.00,"type":"INCOME","category":"Salário"}'

# validação (retorna 400 com mensagem)
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"description":"Café","amount":-5,"type":"EXPENSE"}'

# listar e resumir um período
curl "http://localhost:8080/api/transactions?from=2026-11-01&to=2026-11-30"
curl "http://localhost:8080/api/transactions/summary?from=2026-11-01&to=2026-11-30"
```

## O que aprendi

*(Edite com suas palavras antes de entregar.)*

- Como o `ChatClient` + `@Tool` permite que a IA execute funções reais da aplicação.
- Por que manter as regras de negócio nos casos de uso: assim REST e IA compartilham as mesmas validações.
- Que erros de regra devem voltar para a IA como texto, para ela conseguir explicar o problema ao usuário.
- Como testar o comportamento sem depender de um provedor externo (repositório em memória e relógio fixo).
- O fluxo completo de áudio: transcrição → intenção → ação → resposta falada.
