# SISTEMA-JAVA-MODERNIZADO

> **Workspace de modernização do sistema legado Java.** Este repositório contém toda a documentação, planejamento arquitetural, skills de execução e instruções de engenharia para a migração do monolito para uma arquitetura de microserviços moderna na Azure.

Em poucas horas de trabalho guiado por GitHub Copilot, esta base saiu de um sistema extremamente legado, com acesso direto ao banco, vulnerabilidades críticas e antipatterns espalhados, para uma solução moderna, robusta, segura e escalável. O resultado é uma plataforma alinhada aos pilares do Azure Well-Architected Framework, pronta para evoluir com confiança em cloud.

A modernização tomou como referência o repositório público legado original: [Otavio15/SISTEMA-JAVA](https://github.com/Otavio15/SISTEMA-JAVA).

---

## Visão Executiva

O **SISTEMA-JAVA** é um sistema legado desenvolvido em Java com interface Swing, acesso direto ao banco via JDBC e ausência total de observabilidade ou práticas modernas de segurança. Esta iniciativa de modernização tem como objetivo:

- **Eliminar riscos de segurança críticos** (SQL injection, credenciais expostas)
- **Migrar para microserviços** com Spring Boot 3.x e Java 21
- **Adotar observabilidade nativa** com OpenTelemetry + Azure Monitor
- **Entregar uma experiência web moderna** com frontend React SPA
- **Operar na nuvem** com Azure Container Apps, PostgreSQL gerenciado e CI/CD automatizado

A migração é estruturada em **5 fases progressivas**, com entregas incrementais e sem interrupção do sistema legado durante a transição.

---

## Status do Projeto

| Fase | Descrição | Status |
|------|-----------|--------|
| Fase 1 | Security Hardening | 🟨 Em andamento: credenciais externalizadas, segredos do Container App e base de acesso ao banco ajustados |
| Fase 2 | Spring Boot Migration | 🟨 Em andamento: backend modernizado em Spring Boot, ainda com ajustes de domínio e consolidação de contrato |
| Fase 3 | Containerização & Observabilidade | 🟨 Em andamento: Docker multi-stage, health endpoints e base de observabilidade/containerização preparados |
| Fase 4 | IaC & CI/CD | 🟨 Em andamento: infraestrutura em Terraform com RG, ACR, Container App, APIM e Static Web App |
| Fase 5 | Frontend & Integração | 🟨 Em andamento: SPA React, integração com APIM e hospedagem em Static Web Apps já provisionadas |

### Progresso Atual

- O backend já roda em Spring Boot 3.x com PostgreSQL e está pronto para ser publicado em container.
- A infraestrutura Azure do ambiente `dev` já provisiona backend, APIM e frontend.
- O frontend React já consome a API via APIM e está hospedado em Azure Static Web Apps.
- O trabalho agora está focado em fechar os últimos itens de hardening, observabilidade e automação de entrega.

---

## Documentação Principal

### Assessment & Diagnóstico
| Documento | Descrição |
|-----------|-----------|
| [Executive Summary](docs/assessment/executive-summary.md) | Resumo executivo da análise do sistema legado |
| [Technical Findings](docs/assessment/technical-findings.md) | Achados técnicos detalhados (vulnerabilidades, débito técnico) |
| [Migration Readiness Scorecard](docs/assessment/migration-readiness-scorecard.md) | Scorecard de prontidão para migração |
| [Modernization Opportunities](docs/assessment/modernization-opportunities.md) | Oportunidades de melhoria identificadas |
| [Risks & Mitigations](docs/assessment/risks-and-mitigations.md) | Riscos e planos de mitigação |
| [Dependencies & Integrations](docs/assessment/dependencies-and-integrations.md) | Mapeamento de dependências e integrações |

### Software Design Document (SDD)
| Documento | Descrição |
|-----------|-----------|
| [SDD Overview](docs/sdd/README.md) | Índice geral do SDD |
| [Vision & Scope](docs/sdd/01-vision/vision-and-scope.md) | Visão e escopo da modernização |
| [Functional Requirements](docs/sdd/02-requirements/functional-requirements.md) | Requisitos funcionais |
| [Non-Functional Requirements](docs/sdd/02-requirements/non-functional-requirements.md) | Requisitos não-funcionais (SLAs, performance, segurança) |
| [Target Architecture](docs/sdd/03-architecture/target-architecture.md) | Arquitetura alvo (microserviços, hexagonal) |
| [API Contracts](docs/sdd/04-api-contracts/api-contract-guidelines.md) | Diretrizes de contratos de API (OpenAPI 3.0) |
| [Integration Patterns](docs/sdd/05-data-integration/integration-patterns.md) | Padrões de integração e dados |
| [Security Baseline](docs/sdd/06-reliability-security/security-baseline.md) | Baseline de segurança |
| [Reliability Model](docs/sdd/06-reliability-security/reliability-model.md) | Modelo de confiabilidade e resiliência |
| [CI/CD Strategy](docs/sdd/07-delivery-operability/ci-cd-strategy.md) | Estratégia de entrega contínua |
| [Observability Model](docs/sdd/07-delivery-operability/observability-model.md) | Modelo de observabilidade (OpenTelemetry) |
| [Test Strategy](docs/sdd/08-testing-quality/test-strategy.md) | Estratégia de testes |
| [Migration Backlog](docs/sdd/10-work-items/migration-backlog.md) | Backlog de itens de trabalho |
| [Frontend & BFF Guidelines](docs/sdd/11-frontend-experience/frontend-and-bff-guidelines.md) | Diretrizes de frontend e BFF |

### Decisões Arquiteturais (ADRs)
| ADR | Descrição |
|-----|-----------|
| [ADR-0003: Observability Strategy](docs/sdd/09-adr/ADR-0003-observability-strategy.md) | Decisão: OpenTelemetry + Azure Monitor |
| [ADR-0004: Framework Choice](docs/sdd/09-adr/ADR-0004-framework-choice.md) | Decisão: Spring Boot 3.x vs Quarkus |

### Guias de Execução
| Documento | Descrição |
|-----------|-----------|
| [EXECUTION-GUIDE.md](EXECUTION-GUIDE.md) | Visão geral do fluxo de execução por fase |
| [.skills/README.md](.skills/README.md) | Playbook de skills por fase (how-to) |
| [.instructions/README.md](.instructions/README.md) | Instruções globais de engenharia |
| [Copilot Prompts Library](.instructions/copilot-prompts-library.md) | Prompts validados para uso diário com Copilot |

---

## Regras do Workspace

- O baseline legado em `SISTEMA-JAVA/` **nunca deve ser modificado**
- Todo desenvolvimento ocorre neste folder (`SISTEMA-JAVA-MODERNIZADO/`)
- Seguir o fluxo SDD: documentar antes de codificar
- Branches por fase: `feature/phase-1-*`, `feature/phase-2-*`, etc.

---

## Stack Alvo

| Camada | Tecnologia |
|--------|-----------|
| Backend | Java 21 + Spring Boot 3.x |
| Banco de Dados | PostgreSQL (Azure Database for PostgreSQL) |
| Containerização | Docker + Azure Container Apps |
| Frontend | React SPA + Azure Static Web Apps |
| Observabilidade | OpenTelemetry + Azure Monitor + Application Insights |
| Segredos | Azure Key Vault |
| CI/CD | GitHub Actions |
| IaC | Bicep |

---

## Build e Execução (Maven)

Os comandos operacionais foram movidos para [COMANDOS-DE-EXECUCAO.md](COMANDOS-DE-EXECUCAO.md).

Observações:

- Backend desacoplado em Spring Boot no pacote `com.elevatebsb.sistemajava`.
- Dependências de build do NetBeans/Ant foram removidas do fluxo oficial.

---

## Segregação da UI (Swing -> React)

A camada de interface foi segregada para um frontend web dedicado em `frontend/`, desacoplado do código Swing.

### Objetivo

- Permitir migração incremental das telas sem bloquear evolução do backend.
- Trocar acesso direto a DAO por consumo de contratos HTTP (BFF/API).
- Viabilizar rollout progressivo por domínio: Clientes, Fornecedores, Funcionários e Produtos.

Os comandos de execução do frontend também foram movidos para [COMANDOS-DE-EXECUCAO.md](COMANDOS-DE-EXECUCAO.md).

---

## Princípios de Engenharia

- **SOLID e Clean Code** como base
- **Ports & Adapters** (Hexagonal) para baixo acoplamento
- **Confiabilidade e escalabilidade** como padrão, não opção
- **Microserviços** por domínio de negócio com ownership claro
- **Azure Well-Architected Framework**: reliability, security, performance, operational excellence, cost optimization
