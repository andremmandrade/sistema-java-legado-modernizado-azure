# SISTEMA-JAVA-MODERNIZADO

> **Workspace de modernização do sistema legado Java.** Este repositório contém toda a documentação, planejamento arquitetural, skills de execução e instruções de engenharia para a migração do monolito para uma arquitetura de microserviços moderna na Azure.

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
| Fase 1 | Security Hardening | 🔲 Aguardando |
| Fase 2 | Spring Boot Migration | 🔲 Aguardando |
| Fase 3 | Containerização & Observabilidade | 🔲 Aguardando |
| Fase 4 | IaC & CI/CD | 🔲 Aguardando |
| Fase 5 | Frontend & Integração | 🔲 Aguardando |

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

Fluxo padrão de build deste workspace:

1. Compilar e empacotar backend Spring Boot:

```bash
mvn clean package
```

2. Executar backend Spring Boot:

```bash
java -jar target/sistema-java-modernizado-1.0.0-SNAPSHOT.jar
```

3. (Opcional) Rodar backend sem testes:

```bash
mvn -DskipTests clean package
```

4. Rodar backend em desenvolvimento:

```bash
mvn spring-boot:run
```

5. Build e execução com Docker (com variáveis de ambiente):

```bash
cp .env.example .env
# preencha as variáveis de banco no arquivo .env

docker build -t sistema-java-modernizado:local .
docker run --rm -p 8080:8080 --env-file .env sistema-java-modernizado:local
```

Se preferir, também é possível passar as variáveis diretamente com `-e SPRING_DATASOURCE_URL=... -e SPRING_DATASOURCE_USERNAME=... -e SPRING_DATASOURCE_PASSWORD=...`.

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

### Executar frontend React

```bash
cd frontend
npm install
npm run dev
```

Configuração de endpoint:

```bash
cp .env.example .env
```

Depois ajuste `VITE_API_BASE_URL` para o gateway do APIM ou, se estiver localmente, para o backend alvo.

---

## Princípios de Engenharia

- **SOLID e Clean Code** como base
- **Ports & Adapters** (Hexagonal) para baixo acoplamento
- **Confiabilidade e escalabilidade** como padrão, não opção
- **Microserviços** por domínio de negócio com ownership claro
- **Azure Well-Architected Framework**: reliability, security, performance, operational excellence, cost optimization
