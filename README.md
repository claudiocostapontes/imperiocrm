# Império CRM

**Plataforma SaaS de CRM com IA Embarcada**

[![CI/CD Pipeline](https://github.com/imperiosites/imperio-crm/actions/workflows/ci.yml/badge.svg)](https://github.com/imperiosites/imperio-crm/actions/workflows/ci.yml)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=imperiosites_imperio-crm&metric=coverage)](https://sonarcloud.io/dashboard?id=imperiosites_imperio-crm)
[![License](https://img.shields.io/badge/license-Commercial-blue.svg)](LICENSE)

---

## Sobre

O **Império CRM** é um sistema de CRM moderno, escalável e comercializável, desenvolvido pela **Império Sites Developers**. Focado em pequenas e médias empresas brasileiras, oferece uma experiência similar ao HubSpot, Salesforce e RD Station, com inteligência artificial embarcada e arquitetura enterprise.

### Diferencial: Inteligência Comercial

O módulo **Inteligência Comercial** analisa automaticamente qualquer site (www.empresa.com.br) e gera:
- Análise visual, performance, SEO, acessibilidade e responsividade
- Detecção de tecnologias, CMS, hospedagem e DNS
- Backlinks, palavras-chave e presença em redes sociais
- Sugestões de melhoria e estimativa de custo para modernização
- **Geração automática de proposta comercial personalizada**

---

## Tecnologias

### Backend
| Tecnologia | Versão |
|-----------|--------|
| Java | 21 |
| Spring Boot | 3.5+ |
| Spring Security + OAuth2 + JWT | - |
| Spring Data JPA + Hibernate | - |
| PostgreSQL | 16 |
| Flyway | - |
| Redis | 7 |
| RabbitMQ | 4 |
| Kafka | 7.7+ |
| Spring AI + OpenAI | - |
| OpenAPI 3 / Swagger | - |

### Frontend
| Tecnologia | Versão |
|-----------|--------|
| Angular | 20 |
| Angular Material | 20 (M3) |
| TailwindCSS | 4 |
| RxJS | 7.8 |
| Signals | - |
| PWA | - |
| ngx-charts | - |

### Infraestrutura
| Tecnologia | Uso |
|-----------|-----|
| Docker / Docker Compose | Containerização |
| Nginx | Reverse Proxy |
| GitHub Actions | CI/CD |
| Kubernetes | Orquestração (preparado) |
| Cloudflare | CDN/DNS |
| AWS / Azure | Cloud (preparado) |

---

## Arquitetura

```
┌─────────────────────────────────────────────────────────┐
│                     Clean Architecture                    │
│  ┌──────────┐  ┌──────────┐  ┌────────────────────────┐ │
│  │  Domain   │  │ Use Cases │  │   Infrastructure       │ │
│  │ Entities  │←─│Services  │←─│  Web / Persistence /   │ │
│  │ Value Objs│  │ Ports    │  │  Security / AI / Mess. │ │
│  │ Events    │  │          │  │  Integration / Cache   │ │
│  └──────────┘  └──────────┘  └────────────────────────┘ │
│         ▲            ▲                    ▲              │
│         └────────────┴────────────────────┘              │
│              DDD / Hexagonal / CQRS                       │
└─────────────────────────────────────────────────────────┘
```

### Princípios
- **Clean Architecture** - Separação em camadas concêntricas
- **Domain-Driven Design (DDD)** - Domínio rico e isolado
- **Hexagonal Architecture** - Ports & Adapters
- **SOLID** - Single Responsibility, Open/Closed, etc.
- **CQRS** - Separação de leitura e escrita
- **Event-Driven** - Comunicação assíncrona via RabbitMQ/Kafka
- **API First** - OpenAPI 3 / Swagger como fonte da verdade
- **Multi-tenant** - Discriminator column (tenant_id) desde o início

---

## Módulos

| Módulo | Status | Descrição |
|--------|--------|-----------|
| Dashboard | ✅ | Indicadores em tempo real, gráficos, pipeline |
| CRM | ✅ | Empresas, pessoas, contatos, histórico, tags |
| Pipeline | ✅ | Kanban, drag & drop, estágios personalizáveis |
| Agenda | 🚧 | Compromissos, Google Calendar, Outlook |
| Marketing | 🚧 | Importação, segmentação, campanhas |
| WhatsApp | 🚧 | API Oficial, templates, chat |
| IA | ✅ | Assistente inteligente, 6 agentes especializados |
| Inteligência Comercial | ✅ | Análise de sites, proposta automática |
| Financeiro | 🚧 | Contas, PIX, boletos, fluxo de caixa |
| Propostas | 🚧 | PDF, editor visual, assinatura eletrônica |
| Contratos | 🚧 | Geração automática, versionamento |
| Sites | 🚧 | Domínio, hospedagem, SSL, monitoramento |
| Suporte | 🚧 | Chamados, SLA, Kanban |
| Usuários | ✅ | RBAC, perfis, auditoria |

---

## Roadmap

### Sprint 1 (MVP) ✅
- Arquitetura, autenticação, multi-tenant
- Cadastro de usuários, empresas e contatos
- Flyway migrations (6 esquemas)

### Sprint 2 ✅
- Pipeline comercial (Kanban)
- Dashboard com indicadores
- Importação de contatos

### Sprint 3 🚧
- Propostas e PDF
- Financeiro básico
- Suporte e gestão de sites

### Sprint 4 🚧
- Integração com OpenAI
- Agentes inteligentes (6 especializados)
- Inteligência Comercial

### Sprint 5 🔜
- WhatsApp API oficial
- E-mail marketing
- Google Calendar / Outlook

### Sprint 6 🔜
- Assinatura SaaS
- Faturamento recorrente
- Observabilidade (Prometheus, Grafana)
- Deploy em produção

---

## Como Executar

### Pré-requisitos
- Docker e Docker Compose
- Java 21 (para desenvolvimento)
- Node.js 22 (para frontend)
- Angular CLI 20

### Desenvolvimento

```bash
# Subir infraestrutura
docker compose up -d postgres redis rabbitmq kafka

# Backend
cd backend/imperio-crm
./mvnw spring-boot:run

# Frontend
cd frontend
npm install
ng serve
```

### Produção

```bash
# Build completo
docker compose build

# Subir todos os serviços
docker compose up -d
```

Acessar: `http://localhost`

### Documentação da API

Swagger UI: `http://localhost:8080/api/swagger-ui.html`

OpenAPI: `http://localhost:8080/api/api-docs`

---

## Agentes de IA

O sistema conta com **6 agentes especializados**:

| Agente | Função |
|--------|--------|
| Assistente Comercial | Propostas, follow-up, priorização de leads |
| Assistente Financeiro | Análise financeira, fluxo de caixa |
| Assistente Técnico | Suporte técnico, debug |
| Assistente Marketing | Campanhas, segmentação |
| Assistente Jurídico | Contratos, conformidade |
| Assistente Atendimento | Resposta a clientes, FAQ |

---

## Segurança

- **JWT** com refresh token
- **OAuth2** com suporte a Google/Microsoft
- **RBAC** com perfis hierárquicos
- **MFA** (autenticação de dois fatores)
- **Rate limiting** por IP e usuário
- **LGPD** compliance (privacidade de dados)
- **OWASP Top 10** mitigado
- **Criptografia** de dados sensíveis
- **Auditoria** completa com logs
- **Captcha** em formulários públicos

---

## Licença

**Império Sites Developers** - Todos os direitos reservados.

Este software é proprietário e confidencial. Uso não autorizado é proibido.

---

## Contato

**Império Sites Developers**
- Website: [https://imperiosites.com.br](https://imperiosites.com.br)
- Email: contato@imperiosites.com.br
