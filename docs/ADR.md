# Architecture Decision Records (ADR)

## ADR-001: Clean Architecture com DDD e Hexagonal

**Status:** Accepted  
**Data:** 2025-01-01  
**Decisão:** Utilizar Clean Architecture + DDD + Hexagonal Architecture

**Contexto:** O sistema precisa ser modular, testável e evolutivo, suportando dezenas de milhares de clientes simultâneos.

**Consequências:**
- Domínio totalmente isolado de frameworks e infraestrutura
- Ports & Adapters permitem trocar implementações sem impacto no core
- Testabilidade elevada (domínio puro sem dependências externas)
- Maior complexidade inicial, mas menor custo de manutenção a longo prazo

---

## ADR-002: Multi-tenant via Discriminator Column

**Status:** Accepted  
**Data:** 2025-01-01  
**Decisão:** Schema compartilhado com coluna `tenant_id` em todas as tabelas

**Contexto:** O sistema deve ser multi-tenant desde o início para evitar refatoração futura. A abordagem de schema por tenant aumenta a complexidade operacional e dificulta migrações.

**Consequências:**
- + Isolamento lógico sem custo de schema por tenant
- + Facilidade de migrações Flyway (um schema global)
- + Escalabilidade horizontal simplificada
- - Requer disciplina para não esquecer filtro tenant_id em queries
- - Risco de vazamento de dados entre tenants (mitigado por filtros obrigatórios)
- Uso de ThreadLocal (TenantContext) extraído do JWT para propagação automática

---

## ADR-003: PostgreSQL como Banco de Dados Principal

**Status:** Accepted  
**Data:** 2025-01-01  
**Decisão:** PostgreSQL 16 como banco relacional principal

**Contexto:** Necessidade de suporte a JSONB (para análises de IA e campos dinâmicos), transações ACID, e performance em consultas complexas.

**Consequências:**
- + JSONB para armazenamento flexível de análises e metadados
- +índices GIN para busca em JSONB
- + Performance comprovada em cargas OLTP
- + Suporte robusto a UUID, arrays, enum types
- - Custo operacional maior que SQLite ou H2

---

## ADR-004: Redis para Cache e Sessão

**Status:** Accepted  
**Data:** 2025-01-01  
**Decisão:** Redis 7 como cache distribuído

**Contexto:** O sistema precisa de cache de alta performance para dashboards, consultas frequentes e sessões JWT.

**Consequências:**
- Cache de consultas (companies, people) com TTL configurável
- Cache de sessões JWT (revogação de tokens)
- Cache de resultados de IA (evitar chamadas repetidas à OpenAI)
- Cache de análises de sites (Inteligência Comercial)

---

## ADR-005: Spring AI para Integração com OpenAI

**Status:** Accepted  
**Data:** 2025-01-01  
**Decisão:** Utilizar Spring AI como abstração para chamadas à OpenAI

**Contexto:** O sistema possui 6 agentes de IA com prompts especializados. Spring AI oferece abstração consistente e suporte a token management, retry e fallback.

**Consequências:**
- Prompts específicos por agente (comercial, financeiro, etc.)
- Suporte a function calling para ações como "criar proposta", "enviar email"
- Histórico de conversas armazenado no banco
- Rate limiting através do Resilience4j

---

## ADR-006: CQRS com Kafka para Eventos

**Status:** Accepted  
**Data:** 2025-01-01  
**Decisão:** Kafka para event sourcing e comunicação assíncrona entre módulos

**Contexto:** Eventos de domínio (Lead criado, Proposta aceita, etc.) precisam ser processados assincronamente para não bloquear a request principal.

**Consequências:**
- Eventos publicados no Kafka: lead.created, deal.stage_changed, proposal.accepted, etc.
- RabbitMQ para comandos e tarefas (envio de email, notificações)
- + Desacoplamento entre módulos
- + Escalabilidade horizontal (consumidores paralelos)
- - Complexidade operacional (precisa gerenciar Kafka)

---

## ADR-007: Angular 20 com Standalone Components

**Status:** Accepted  
**Data:** 2025-01-01  
**Decisão:** Angular 20 com standalone components, Signals, e lazy loading

**Contexto:** Frontend moderno e reativo, com suporte a dark mode, PWA e animações.

**Consequências:**
- Standalone components eliminam NgModules
- Signals para estado reativo (auth, theme, sidebar)
- Lazy loading para todos os módulos (performance)
- Angular Material M3 com TailwindCSS para estilização
- PWA instalável com service worker
- pt-BR como locale padrão

---

## ADR-008: Flyway para Migrations

**Status:** Accepted  
**Data:** 2025-01-01  
**Decisão:** Flyway como ferramenta exclusiva de migração de banco

**Contexto:** Nenhuma tabela pode ser criada manualmente. Todas as mudanças no schema devem passar por migrations versionadas.

**Consequências:**
- 6 migrations iniciais (V1 a V6) cobrindo todo o schema
- validação de migrações em cada deploy
- Baseline on migrate para ambientes existentes
- Versionamento semântico (V{numero}__{descricao}.sql)

---

## ADR-009: API First com OpenAPI 3 / Swagger

**Status:** Accepted  
**Data:** 2025-01-01  
**Decisão:** Documentação da API via OpenAPI 3 com Swagger UI

**Contexto:** Todo endpoint deve possuir documentação. A API é o contrato do sistema.

**Consequências:**
- springdoc-openapi para geração automática
- Anotações @Operation, @ApiResponse, @Tag nos controllers
- Swagger UI disponível em /api/swagger-ui.html
- Geração de client HTTP a partir do OpenAPI spec

---

## ADR-010: Virtual Threads (Project Loom)

**Status:** Accepted  
**Data:** 2025-01-01  
**Decisão:** Utilizar virtual threads do Java 21 para tarefas I/O-bound

**Contexto:** Java 21 oferece virtual threads como recurso estável, permitindo alta concorrência sem complexidade de reativos.

**Consequências:**
- spring.threads.virtual.enabled=true no application.yml
- + Alta throughput para chamadas HTTP, JDBC, Redis
- + Código imperativo simples (sem reactive streams no backend principal)
- - Virtual threads não são adequadas para tarefas CPU-bound (uso de plataforma threads para IA/heavy computation)
