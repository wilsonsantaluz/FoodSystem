# FoodSystem

Sistema demonstrativo local de gestão de restaurante desenvolvido em Java, GraphQL e Angular.

> **MVP 0.1:** catálogo, cardápio e checkout de balcão. Projeto de estudo; não está homologado para operação comercial ou fiscal.

## Funcionalidades
- **Produtos:** categorias, código único, descrição, unidade, preço em centavos, ativo/inativo, pesquisa e edição modal.
- **Cardápio:** produtos ativos com visibilidade configurável e filtros por categoria.
- **PDV:** seleção por categoria, carrinho, quantidade, pagamento manual em dinheiro, PIX ou cartão; troco e registro de venda transacional com proteção contra duplicidade.

O carrinho é temporário no navegador. Não há comandas persistidas, emissão fiscal, estoque, TEF, integração de pagamentos, delivery ou multiempresa.
Não há autenticação no MVP: executar somente em ambiente local de demonstração.

## Stack
Java 25 LTS · Spring Boot 4.1.3 · Spring for GraphQL · JPA/Hibernate · Flyway · H2 em arquivo · Angular 22 · TypeScript · Docker Compose · GitHub Actions.

## Executar com Docker

```bash
docker compose up --build -d
```

Acesse http://localhost:8080. O perfil demo cria dados fictícios apenas quando o cadastro está vazio. Para iniciar sem dados: defina `SPRING_PROFILES_ACTIVE=` explicitamente em ambiente de execução (na configuração de release, o padrão já é vazio).
O banco permanece no volume `foodsystem-data`; atualizar o container não apaga o banco.

```bash
docker compose logs -f app
docker compose down
```

Não utilize `down -v` com dados que deseja preservar.

## Desenvolvimento local

Pré-requisitos: JDK 25, Maven 3.9+, Node.js 24.15+.

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

Em outro terminal:

```bash
cd frontend
npm ci
npm start
```

Acesse http://localhost:4200. As solicitações GraphQL passam pelo proxy de desenvolvimento.

## Testes
```bash
cd backend && mvn verify
cd ../frontend && npm ci && npm test && npm run build
```

O Dockerfile executa os testes e o build antes de produzir a imagem final.

## GitHub Actions: CI e entrega contínua
O workflow [.github/workflows/ci-cd.yml](.github/workflows/ci-cd.yml) executa build, testes e smoke test HTTP.
Push na main ou tag v* publica a **mesma imagem validada** no GitHub Container Registry:
- `ghcr.io/wilsonsantaluz/foodsystem:latest` — main
- `ghcr.io/wilsonsantaluz/foodsystem:sha-<commit>` — versão por commit
- `ghcr.io/wilsonsantaluz/foodsystem:v0.1.0` — quando a tag correspondente for criada

Para executar uma imagem publicada, autentique no GHCR se necessário:
```bash
docker compose -f compose.release.yml pull
docker compose -f compose.release.yml up -d
```
Defina FOODSYSTEM_IMAGE para selecionar uma tag específica.
A publicação de artefatos é CD; deploy automático em VPS/cloud ainda não está configurado.

## Evolução de mensageria
```bash
docker compose --profile messaging up -d
```
O broker RabbitMQ fica opcional, com console de desenvolvimento em http://localhost:15672.
As credenciais de exemplo são apenas locais; altere-as antes de uso compartilhado.
Não existe integração AMQP ativa no MVP. Veja [arquitetura e evolução](docs/ARQUITETURA.md).

## Documentação
- [Arquitetura, segurança e evolução](docs/ARQUITETURA.md)
- [Design system e aparência](docs/APARENCIA.md)
