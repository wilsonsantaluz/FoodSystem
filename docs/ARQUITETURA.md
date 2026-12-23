# Arquitetura e evolução

## MVP
Monólito modular Java 25 LTS + Spring Boot 4.1.3, Spring GraphQL, JPA/Hibernate,
Flyway e H2 em arquivo; Angular 22.
O contêiner serve o Angular estático e GraphQL pela mesma origem HTTP.
H2 reside em volume persistente e é acessado exclusivamente pelo backend.
A aplicação deve rodar em uma instância; não compartilhar o arquivo H2 com réplicas.

Módulos: catalog (produtos/categorias), menu (oferta/visibilidade), sales (checkout/itens),
shared (tratamento de erros). Controllers GraphQL delegam operações e retornam DTOs.
O MVP usa entidades JPA com métodos de domínio; uma separação física de entidades de persistência
e domínio pode ser introduzida quando houver necessidade concreta.

Valores monetários são long em centavos no Java e strings de inteiros no GraphQL, evitando
o limite do scalar Int (32 bits). O navegador aceita valores decimais com duas casas;
o servidor calcula totais e recusa alteração de preço durante checkout.
Checkout transacional e idempotente por chave de operação e hash do comando. A venda guarda
nome e preço efetivo do produto. Alteração de produto usa controle otimista via @Version.

## RabbitMQ — posterior
O perfil Compose `messaging` disponibiliza broker somente para desenvolvimento.
O fluxo de venda NÃO depende do RabbitMQ; nenhum evento é publicado no MVP.

Proposta:
1. Criar evento de domínio SaleCompleted com eventId, saleId, timestamp, total e schemaVersion.
2. Persistir evento na tabela outbox na mesma transação do checkout.
3. Publicador assíncrono para exchange topic foodsystem.events, routing key sales.completed.v1,
   com publisher confirms; reenviar em caso de falha e marcar enviado após confirmação.
4. Consumidores idempotentes guardam eventId processado; retries limitados e dead-letter queue.
5. Aplicar nos casos de uso reais (impressão, indicadores, produção), sem transformar catálogo
   e PDV em microserviços prematuramente.
6. Testar falha do broker, duplicatas e retomada com integração real quando o fluxo for implementado.

## CI/CD
Pull requests e pushes compilam e testam o projeto dentro do Dockerfile.
O mesmo container é iniciado para smoke test. Somente após sucesso, main/tags geram
um artefato com o JAR validado e checksum. A VPS Oracle recebe o release via SSH,
monta o runtime nativo na arquitetura da instância, preserva o volume e valida a saúde.
A publicação no GHCR é opcional e independente; não é requisito para deploy.
Deploy remoto na main depende de configuração explícita de acesso e da variável
ORACLE_DEPLOY_ENABLED. A aplicação permanece em loopback e o proxy HTTPS protege
todas as rotas da demonstração. Ver [deploy Oracle](DEPLOY-ORACLE.md).

## Segurança e limites
Bootstrap de demonstração: bind padrão em loopback, não publicar em rede pública.
Antes de uso comercial, adicionar autenticação/autorização, reforçar limites GraphQL, paginação adicional,
proteção de mutações, auditoria do operador e testes de concorrência.
Usar backup H2 consistente (aplicação parada ou mecanismo próprio de backup); nunca apagar o volume
para atualizar. Não usar docker compose down -v em dados de trabalho.
