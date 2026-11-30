# Lab Padrões de Projeto — Loja em Java Puro

Projeto do desafio final de **Padrões de Projeto (Design Patterns)**. Em vez de mostrar cada padrão isolado, aqui eles **trabalham juntos** num mesmo domínio: o processamento de pedidos de uma loja virtual.

Java 17+, **sem frameworks e sem dependências externas** (só o JDK).

## Padrões aplicados

| Padrão | Onde está | Problema que resolve |
|---|---|---|
| **Singleton** | `singleton/Configuracao` | Uma única fonte de configurações da loja (frete grátis, mínimo do boleto). Usa o *Lazy Holder*, thread-safe sem `synchronized`. |
| **Strategy** | `strategy/frete/*`, `strategy/desconto/*` | Regras de frete (econômico, expresso, retirada) e de desconto (percentual, valor fixo) intercambiáveis, sem `if/else` gigante no `Pedido`. |
| **Factory** | `factory/FreteFactory`, `factory/CupomFactory` | Escolhe a Strategy certa a partir de um enum (`TipoFrete`) ou do código do cupom (`PROMO10`). |
| **Builder** | `Pedido.Builder` | Monta o `Pedido` com API fluente e valida os campos obrigatórios. |
| **Chain of Responsibility** | `chain/*` | Validação em elos independentes: itens → estoque → endereço → pagamento. Dá para reordenar ou adicionar regras sem tocar nas outras. |
| **Observer** | `observer/*` | Mudanças de status disparam e-mail, SMS e auditoria sem o fluxo principal conhecer cada um. |
| **Facade** | `facade/LojaFacade` | Esconde toda a orquestração atrás de `realizarPedido`, `enviar` e `cancelar`. |
| *Null Object* (extra) | `strategy/desconto/SemDesconto` | Pedido sem cupom não precisa de `if (cupom != null)`. |

## Como as peças se conectam

```mermaid
flowchart LR
    Main --> Facade[LojaFacade]
    Facade -->|Builder| Pedido
    Pedido -->|Factory| Strategy[Strategy: frete e desconto]
    Pedido -.consulta.-> Config[(Singleton: Configuracao)]
    Facade --> Chain[Chain: Itens → Estoque → Endereço → Pagamento]
    Facade -->|muda status| Publicador[Observer: PublicadorDePedidos]
    Publicador --> Email & SMS & Auditoria
```

Fluxo de `realizarPedido`: **Builder** cria o pedido (e a **Factory** injeta as **Strategies**) → a **Chain** valida → se recusar, status `REJEITADO` e exceção → se aprovar, baixa o estoque e o **Observer** notifica `VALIDADO` e `PAGO`.

## Como executar

Requer JDK 17 ou superior.

### Só com o JDK (sem Maven)

```bash
mkdir out
javac -encoding UTF-8 -d out $(find src -name '*.java')

# Demonstração completa
java -Dstdout.encoding=UTF-8 -cp out br.com.portfolio.padroes.Main

# 23 verificações automáticas (sai com código 1 se algo falhar)
java -Dstdout.encoding=UTF-8 -cp out br.com.portfolio.padroes.VerificacaoPadroes
```

> No Windows (PowerShell), troque `$(find ...)` por `(Get-ChildItem -Recurse -Filter *.java src).FullName`.
> O `-Dstdout.encoding=UTF-8` evita acentos quebrados no console.

### Com Maven

```bash
mvn compile exec:java
```

### No IntelliJ

Abra a pasta do projeto, marque `src/main/java` e `src/test/java` como *Sources* (ou importe como projeto Maven) e execute `Main` ou `VerificacaoPadroes`.

## Exemplo de saída (trecho)

```
=== 1) Pedido válido: frete EXPRESSO + cupom PROMO10 ===
   [AUDIT] pedido #1001: CRIADO -> VALIDADO
   [EMAIL] Loja Padrões -> ana@email.com: seu pedido #1001 agora está VALIDADO
   [AUDIT] pedido #1001: VALIDADO -> PAGO
   [SMS]   (11) 99999-0001: pedido #1001 PAGO
   Pedido #1001 | subtotal R$ 410,00 | Desconto de 10% (-R$ 41,00) | Frete expresso (+R$ 36,00) | TOTAL R$ 405,00 | PIX | PAGO

=== 3) Estoque insuficiente: a cadeia de validação recusa ===
   RECUSADO: Estoque insuficiente para 'Monitor' (pedido: 3, disponível: 1)
```

## Regras de negócio

- **Frete econômico:** R$ 15,00 + R$ 0,50 por unidade; **grátis** a partir de R$ 300,00 de subtotal.
- **Frete expresso:** R$ 30,00 + R$ 2,00 por unidade.
- **Retirada na loja:** R$ 0,00 e dispensa CEP.
- **Cupons:** `PROMO10` (10%), `PROMO20` (20%), `VALE20` (R$ 20,00 fixos, limitado ao subtotal).
- **Boleto:** só para pedidos de no mínimo R$ 30,00.
- **Status:** `CRIADO → VALIDADO → PAGO → ENVIADO`; também `CANCELADO` (devolve o estoque) e `REJEITADO`. Pedido enviado não pode ser cancelado.

## Estrutura

```
src/main/java/br/com/portfolio/padroes/
├── Main.java
├── singleton/    Configuracao
├── model/        Pedido (+ Builder), Item, Cliente, Endereco, Estoque, enums
├── strategy/     frete/ (3 estratégias)  desconto/ (3 estratégias)
├── factory/      FreteFactory, CupomFactory
├── chain/        ValidadorPedido + 4 elos
├── observer/     Publicador + Email, SMS, Auditoria
├── facade/       LojaFacade
└── util/         Dinheiro
src/test/java/.../VerificacaoPadroes.java
```

## Como evoluir (ideias)

- Adicionar um novo frete: crie uma classe `CalculoFrete`, um valor no enum `TipoFrete` e um `case` na `FreteFactory`. Nada mais muda — esse é o ponto da Strategy.
- Novo elo de validação (ex.: limite de itens por pedido): estenda `ValidadorPedido` e inclua na `cadeia(...)` da `LojaFacade`.
- Trocar `System.out` por um logger real ou por um *adapter* de envio de e-mail (**Adapter**).
- Expor a `LojaFacade` como API REST com **Spring Boot**, injetando observadores e validadores como beans.
- Migrar o JUnit: `VerificacaoPadroes` foi escrita sem dependências para rodar só com o JDK, mas cada `verificar(...)` vira um `@Test` quase direto.

## Referências

- [lab-padroes-projeto-java](https://github.com/digitalinnovationone/lab-padroes-projeto-java) (Java puro)
- [lab-padroes-projeto-spring](https://github.com/digitalinnovationone/lab-padroes-projeto-spring) (Spring)
