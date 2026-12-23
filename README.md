# FoodSystem

Aplicação demonstrativa de gestão para restaurantes, com **Java + Spring Boot + GraphQL + Angular**, inspirada nas regras de negócio do [RhemAliceFood-Net](https://github.com/wilsonsantaluz/RhemAliceFood-Net).

> **Estado:** planejamento / bootstrap. Ainda não há backend ou frontend implementado.

## Objetivo

Construir um MVP independente, local-first, com três fluxos:

1. **Produtos:** categorias, unidades, código, descrição, preço, ativo/inativo e pesquisa.
2. **Cardápio:** associação dos produtos, ordem de exibição, disponibilidade e consultas por categoria.
3. **PDV:** abertura de pedido, inclusão/remoção de itens, ajuste de quantidades, cálculo de total, fechamento e registro de pagamento manual (dinheiro/PIX/cartão).

Fora do MVP: fiscal/NFC-e, TEF, estoque, compras, cozinha, delivery, financeiro contábil e SaaS multi-tenant.

## Stack proposta

- **Java 25 LTS** (Java 27 será avaliado separadamente para experimentação)
- **Spring Boot 4.x** + Spring for GraphQL
- **Jakarta Persistence / Hibernate** com Spring Data JPA
- **H2 em arquivo** + Flyway para persistência local sem servidor de banco
- **Angular 22** + TypeScript + Angular Material + Apollo Angular ou graphql-request (a decidir no bootstrap)
- **Maven Wrapper**, JUnit, Mockito, testes de integração, Vitest
- Versões exatas fixadas e verificadas durante o bootstrap

SQLite fica como alternativa de pesquisa: o suporte JPA exige dialeto comunitário, que deve ser testado antes de substituição.

## Estrutura alvo

```text
FoodSystem/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/br/com/foodsystem/
│       │   │   ├── catalog/
│       │   │   │   ├── domain/
│       │   │   │   ├── application/
│       │   │   │   ├── infrastructure/
│       │   │   │   └── graphql/
│       │   │   ├── menu/
│       │   │   ├── sales/
│       │   │   └── shared/
│       │   └── resources/
│       │       ├── graphql/
│       │       └── db/migration/
│       └── test/
├── frontend/
│   └── src/app/
│       ├── core/
│       ├── shared/
│       └── features/
│           ├── products/
│           ├── menu/
│           └── pos/
├── docs/
│   ├── scope.md
│   └── migration-map.md
└── README.md
```

**Arquitetura:** monólito modular; domínios e regras independentes de JPA e GraphQL; controllers/resolvers delegam a casos de uso; repositórios e transações na infraestrutura. Evitar abstrações extras sem necessidade.

## Regras iniciais

- Dinheiro representado em **centavos inteiros** (`long`), nunca `double` ou `float`.
- Código de produto único, normalizado sem diferenciação de maiúsculas/minúsculas.
- Pedido armazena snapshot do nome e preço unitário, preservando histórico.
- Itens e pagamentos usam transações de banco; fechamento é atômico.
- Não permitir modificar pedido pago ou cancelado.
- Alterações de quantidade devem recalcular totais no servidor.
- Mutações de finalização precisam de proteção contra duplicação (idempotência).
- Exclusão de produto já vendido não deve apagar seu histórico.
- Banco local fica fora do repositório e deve admitir backup consistente.
- API GraphQL limitada por paginação, profundidade/complexidade e autorização; não expor entidades JPA diretamente.
- Nunca realizar operações destrutivas sobre banco de origem ou banco local sem autorização explícita.

## Referências de migração

Consultar as regras, sem copiar ou alterar a origem, em `RhemAliceFood-Net`:

- `src/01-Core/RhemAliceFood.Domain/Entities/Catalog/Product.cs`
- `src/01-Core/RhemAliceFood.Domain/Entities/Catalog/ProductPrice.cs`
- `src/01-Core/RhemAliceFood.Domain/Entities/Sales/OrderEntities.cs`
- `src/01-Core/RhemAliceFood.Application/Modules/Catalog/MenuViewService.cs`
- `src/01-Core/RhemAliceFood.Application/Modules/Sales/OrderService.cs`
- `src/01-Core/RhemAliceFood.Application/Modules/Sales/CashAndPaymentService.cs`
- `docs/business-rules.md`

## Ordem de implementação

1. Bootstrap Spring, H2, Flyway, GraphQL e teste de execução.
2. Entidades, migrações e CRUD de produtos/categorias com validação.
3. Cardápio e consultas GraphQL.
4. Pedido/itens, valores em centavos, fechamento transacional e idempotência.
5. Angular com três áreas, grid + modal e PDV denso com atalhos.
6. Testes, seed fictício opcional, CI e instruções de execução local.

## Execução

Os comandos executáveis serão documentados depois que o código e os wrappers forem adicionados. O README não declara funcionalidades ainda inexistentes como concluídas.

## Licença e proveniência

A origem `RhemAliceFood-Net` é privada. A migração deve ser uma **reimplementação independente** de conceitos e regras permitidos, verificando autorização e titularidade antes de transferir fontes, dados, imagens ou outros ativos ao repositório público.
