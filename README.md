# ms-algashop-meta

Projeto de estudo e prática de e-commerce em arquitetura de microsserviços, com foco em Domain-Driven Design (DDD), modelagem de domínio e regras de negócio.

## Status

Em desenvolvimento.

Testes: 19 testes unitários passaram (0 falhas, 0 ignorados) — executado em 2026-09-16.



Este repositório está sendo evoluído para aplicar conceitos de arquitetura, modelagem de domínio e boas práticas de desenvolvimento, seguindo a linha de estudo da Algaworks.

## Objetivo do projeto

Construir uma base para um ecommerce robusto, com foco em:
- modelagem do domínio
- entidades e value objects
- agregados e aggregate root
- regras de negócio encapsuladas
- testes automatizados
- microsserviços
- evolução gradual da arquitetura

## Estrutura do repositório

```text
ms-algashop-meta/
├── README.md
├── .gitignore
├── docs/
│   └── ms-algashop-docs/
└── microservices/
    └── ms-algashop-ordering/
```

### Microserviço principal

- `microservices/ms-algashop-ordering` - microsserviço responsável pelo domínio de pedidos, clientes e regras do ecommerce.

### Documentação

- `docs/ms-algashop-docs` - material de apoio, diagramas e documentação do projeto.

## Tecnologias

- Java
- Spring Boot
- Gradle
- JUnit
- DDD
- Microserviços

## Padrões e conceitos em estudo

### Bounded Context
Limite em que um modelo de domínio e seus termos têm um só significado. Cada contexto vira um microsserviço.

Exemplo:
- `ms-algashop-ordering` é o contexto de pedidos e clientes

### Typed ID
Identificadores com tipo próprio, que impedem trocar o id de um pedido pelo de um cliente.

Exemplos:
- `OrderId`
- `CustomerId`
- `ProductId`

### Test Data Builder
Monta objetos prontos para os testes.

Exemplo:
- `CustomerTestDataBuilder`

### Entity
Entidades com identidade própria, que mudam ao longo do tempo.

Exemplos:
- `Customer`
- `Order`
- `OrderItem`

### Value Object
Objetos imutáveis que representam valor, não identidade.

Exemplos:
- `Money`
- `Quantity`
- `Address`
- `Email`
- `Phone`
- `Document`

### Aggregate / Aggregate Root
Agrupamentos de entidades e value objects tratados como uma unidade.

Exemplo:
- `Order` como aggregate root
- `OrderItem` como parte do agregado

### Factory
Criação de objetos complexos com intenção explícita.

Exemplos:
- `Order.draft(...)`
- `OrderItem.brandNew(...)`

### Builder
Construção de objetos com muitos parâmetros ou cenários específicos.

Exemplos:
- `Order.existing()`
- `OrderItem.existing()`
- `OrderItem.brandNew()`

### Repository
Abstrai acesso e persistência do domínio.

### Domain Service
Centraliza regras de negócio que não pertencem a uma entidade específica.

### Domain Event
Representa eventos do negócio que podem disparar ações futuras.

### Specification
Representa regras de validação e seleção de domínio.

### Strategy
Encapsula diferentes formas de executar uma regra ou algoritmo.

### Chain of Responsibility
Permite validar regras em sequência.

### Dependency Injection
Reduz acoplamento e melhora testes e manutenção.

## Arquitetura alvo na AWS

Este é o desenho de onde quero chegar, com serviços nativos da AWS. É um desafio que defini para mim depois de concluir a versão do curso, mexendo o mínimo possível nas regras de negócio. Hoje só o serviço **Ordering** tem código neste repositório.

<img src="docs/arquitetura-aws-nativa.svg" width="100%" alt="Arquitetura alvo do AlgaShop na AWS, com SNS, SQS, Step Functions, Lambda, EventBridge e CloudFormation. O serviço Ordering está em desenvolvimento.">

| Camada | Tecnologias | Patterns |
|---|---|---|
| Entrada | E-commerce Web App, Admin Web App (Angular), Load Balancer, Spring Cloud Gateway, OAuth2 | API Gateway, BFF, API Composition, Service Discovery, Load Balancing |
| Rede | Amazon VPC, subnets públicas e privadas, Internet Gateway, NAT Gateway | |
| Microsserviços | Ordering, Product Catalog, Billing, Notifications, Insights, Auth Server | Bounded Context, Aggregate, Domain Event, bancos separados por contexto |
| Execução | Amazon EKS com node groups EC2, HPA e Helm, AWS Lambda, Spring Boot | Arquitetura Hexagonal, Circuit Breaker, Retry, Timeout, Health Check |
| Eventos | Amazon SNS, Amazon SQS | Publish/Subscribe, Fan-out, Transactional Outbox, Idempotência, Dead Letter Queue |
| Orquestração | AWS Step Functions, AWS Lambda, Amazon EventBridge | Saga orquestrada, tarefas agendadas |
| Dados | Amazon RDS (PostgreSQL), Amazon DocumentDB (API do MongoDB), ElastiCache (Valkey), Amazon S3 | |
| Segurança e configuração | AWS IAM, AWS ACM, Secrets Manager, Parameter Store | |
| Infraestrutura e entrega | AWS CloudFormation, Docker, GitLab CI/CD | |
| Observabilidade | OpenTelemetry, Amazon CloudWatch, AWS X-Ray, Amazon Managed Grafana | Logs centralizados, Tracing distribuído, Métricas e alertas, Correlation ID |

## Etapa 1: versão do curso, com Kafka

É a versão que estou construindo agora, seguindo a Formação Especialista Microsserviços da AlgaWorks. A adaptação para a AWS é minha.

<img src="docs/arquitetura-kafka.svg" width="100%" alt="Primeira etapa do AlgaShop, com Amazon MSK (Kafka) nos eventos e OpenTofu na infraestrutura.">

| Camada | Tecnologias | Patterns |
|---|---|---|
| Entrada | E-commerce Web App, Admin Web App (Angular), Load Balancer, Spring Cloud Gateway, OAuth2 | API Gateway, BFF, API Composition, Service Discovery, Load Balancing |
| Rede | Amazon VPC, subnets públicas e privadas, Internet Gateway, NAT Gateway | |
| Microsserviços | Ordering, Product Catalog, Billing, Billing Scheduler, Notifications, Insights, Auth Server | Bounded Context, Aggregate, Domain Event, bancos separados por contexto |
| Execução | Amazon EKS com node groups EC2, HPA e Helm, Spring Boot | Arquitetura Hexagonal, Circuit Breaker, Retry, Timeout, Health Check |
| Eventos | Amazon MSK (Kafka), Debezium | Saga, Transactional Outbox, Event Notification, CDC, Idempotência, Dead Letter |
| Dados | Amazon RDS (PostgreSQL), Amazon DocumentDB (API do MongoDB), ElastiCache (Valkey), Amazon S3 | |
| Segurança e configuração | AWS IAM, AWS ACM, Secrets Manager, Parameter Store | |
| Infraestrutura e entrega | OpenTofu, Docker, GitLab CI/CD | |
| Observabilidade | OpenTelemetry, Prometheus, Grafana, Loki, Tempo | |

## Da etapa 1 para a arquitetura alvo

| Etapa 1 (curso) | Arquitetura alvo | O que muda |
|---|---|---|
| Amazon MSK (Kafka) | Amazon SNS e Amazon SQS | Menos operação, mas sem reler eventos antigos como no Kafka |
| Saga por eventos | AWS Step Functions e AWS Lambda | O fluxo de cobrança e estorno fica visível em um só lugar |
| Billing Scheduler | Amazon EventBridge e AWS Lambda | A tarefa agendada deixa de ser um serviço sempre ligado |
| Prometheus, Loki, Tempo e Grafana | Amazon CloudWatch, AWS X-Ray e Amazon Managed Grafana | O OpenTelemetry continua nos serviços; muda só para onde os dados vão |
| OpenTofu | AWS CloudFormation | Infraestrutura como código com a ferramenta da própria AWS |

**Etapas do desafio**

- [ ] Concluir o AlgaShop com Kafka, como na formação
- [ ] Trocar o Kafka por SNS e SQS no Notifications
- [ ] Levar a troca para o Insights
- [ ] Passar a cobrança agendada para EventBridge e Lambda
- [ ] Orquestrar a saga do pedido com Step Functions
- [ ] Levar logs, métricas e traces para CloudWatch e X-Ray
- [ ] Criar a infraestrutura com CloudFormation

## Arquitetura em evolução

A ideia do projeto é evoluir em etapas:

1. modelar o domínio corretamente
2. criar entidades e value objects
3. definir aggregados e regras de consistência
4. usar builders e factories para criação segura
5. validar regras com domain services/specifications
6. preparar persistência e integração
7. evoluir para microsserviços e infraestrutura na AWS

## Fluxo de domínio atual

A base atual já contempla modelos de pedido, cliente, itens, valor e status.

O fluxo principal em estudo é:
- criar pedido
- validar dados
- adicionar itens
- calcular valor total
- pagar
- preparar entrega
- entregar
- cancelar quando aplicável

## Como executar

Acesse o microsserviço e rode:

```bash
cd microservices/ms-algashop-ordering
./gradlew bootRun
```

No Windows:

```powershell
cd microservices\ms-algashop-ordering
gradlew.bat bootRun
```

## Próximos passos

- revisar e reforçar regras de negócio do pedido
- implementar mais regras de status e transição
- adicionar persistência com banco de dados
- criar repositories e serviços de aplicação
- evoluir para novos microsserviços
- preparar infraestrutura e deploy na AWS
- automatizar CI/CD

## Observação

Este repositório é um projeto de estudo em evolução contínua. A estrutura e os conceitos serão ajustados conforme o domínio for ficando mais rico e a arquitetura for amadurecendo.

## Repositório

- GitHub: https://github.com/marcello222/ms-algashop-meta

