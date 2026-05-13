# Skills & Instructions Structure Overview

## 📁 Complete Folder Structure

```
SISTEMA-JAVA-MODERNIZADO/
│
├── docs/
│   ├── sdd/               ← Spec-Driven Development (11 sections)
│   │   ├── 09-adr/        ← Architectural Decision Records
│   │   │   ├── ADR-0001-architectural-style.md
│   │   │   ├── ADR-0002-azure-container-apps.md
│   │   │   ├── ADR-0003-observability-strategy.md ⭐ KEY DECISION
│   │   │   └── ADR-0004-framework-choice.md ⭐ SPRING BOOT vs QUARKUS
│   │   └── ... (other SDD sections)
│   ├── assessment/        ← Technical assessment artifacts (7 documents)
│   └── plano-modernizacao.md
│
├── .skills/               ← EXECUTION PLAYBOOK (phase-by-phase)
│   │
│   ├── README.md          ← Master index (read first!)
│   │                         • Observability strategy (ADR-0003)
│   │                         • 5 phases overview
│   │                         • Prerequisites matrix
│   │                         • Effort breakdown per phase
│   │                         • Quick reference cross-tabs
│   │
│   ├── phase-1-security-hardening/
│   │   ├── fix-sql-injection-patterns.md              (5 days)
│   │   ├── externalize-credentials.md                (2 days)
│   │   ├── setup-connection-pooling.md               (1 day)
│   │   └── implement-structured-logging.md           (3 days) ⭐ Baseline for OTel
│   │
│   ├── phase-2-spring-boot-migration/
│   │   ├── setup-spring-boot-project.md              (1 day) ⭐ Add OpenTelemetry lib
│   │   ├── jpa-entity-mapping.md                     (4 days)
│   │   ├── implement-repositories.md                 (3 days)
│   │   ├── create-rest-controllers.md                (3 days)
│   │   └── validation-and-error-handling.md          (2 days)
│   │
│   ├── phase-3-containerization/
│   │   ├── dockerfile-best-practices.md              (2 days)
│   │   ├── multi-stage-builds.md                     (1 day)
│   │   ├── health-checks-and-liveness.md             (1 day)
│   │   └── enable-opentelemetry-azure-monitor.md     (2 days) ⭐ CORE PHASE 3
│   │
│   ├── phase-4-iac-and-cicd/
│   │   ├── bicep-for-container-apps.md               (2 days)
│   │   ├── github-actions-pipeline.md                (3 days)
│   │   ├── progressive-deployment.md                 (2 days)
│   │   └── opentelemetry-metrics-and-autoscaling.md  (2 days) ⭐ OTel METRICS
│   │
│   └── phase-5-frontend-and-integration/
│       ├── react-vite-spa-scaffold.md                (2 days)
│       ├── bff-pattern-implementation.md             (3 days)
│       ├── entra-id-authentication.md                (2 days)
│       ├── opentelemetry-frontend-tracing.md         (2 days) ⭐ END-TO-END TRACING
│       └── azure-static-web-apps-hosting.md          (1 day)
│
└── .instructions/         ← GLOBAL PRACTICES (apply to all phases)
    │
    ├── README.md          ← Instructions index
    │                         • Observability strategy (ADR-0003)
    │                         • When to use each guide
    │                         • Quick navigation by task
    │
    ├── copilot-prompts-library.md  ← ⭐ USE THIS DAILY!
    │                                  • 20+ pre-tested prompts
    │                                  • Expected outputs
    │                                  • Validation steps
    │                                  • All 5 phases covered
    │                                  • ⭐ OpenTelemetry sections (Phase 3, 4, 5)
    │                                  • Spring Boot vs Quarkus decision
    │
    ├── testing-strategy-execution.md      (TBD)
    │                                      • Unit/integration/E2E patterns
    │                                      • JUnit 5, Mockito, TestContainers
    │                                      • Coverage targets
    │
    ├── security-checklist.md              (TBD)
    │                                      • Pre-commit checklist
    │                                      • SQL injection, XSS, secrets
    │                                      • OWASP Top 10 review
    │
    ├── code-review-standards.md           (TBD)
    │                                      • SOLID principles
    │                                      • Clean code checklist
    │                                      • Architecture review
    │
    └── troubleshooting-common-issues.md   (TBD)
                                           • Phase 1-5 common errors
                                           • OpenTelemetry troubleshooting
```

---

## 🎯 How to Use This Structure

### During Sprint Planning
1. Open `.skills/README.md` → Read "Phase N: [Name]"
2. Check effort breakdown (e.g., "Phase 1 = 11 days for 2 developers")
3. Identify dependencies (can we parallelize?)
4. Assign stories to team members

### During Daily Development
1. **Morning**: Read one skill document (e.g., `fix-sql-injection-patterns.md`)
2. **Coding**: Copy prompt from `.instructions/copilot-prompts-library.md`
3. **Review**: Run code against `.instructions/security-checklist.md`
4. **Commit**: Verify all boxes checked
5. **If stuck**: Check `.instructions/troubleshooting-common-issues.md`

### Before Each Commit
```
□ Code written & tested (skill document guidance)
□ Copilot prompt copied & validated (instructions/copilot-prompts-library.md)
□ Security review completed (instructions/security-checklist.md)
□ Code review checklist passed (instructions/code-review-standards.md)
□ Tests passing (instructions/testing-strategy-execution.md)
→ COMMIT
```

### If Build Fails or Tests Break
1. Check error message
2. Search `.instructions/troubleshooting-common-issues.md` for matching error
3. Follow diagnosis + fix steps
4. If not found, add new entry with solution (contribute back!)

---

## 📊 Effort Summary

### Phase 1: Security Hardening (11 days)
| Skill | Effort | Owner | Status |
|-------|--------|-------|--------|
| SQL Injection Fixes | 5 days | Dev 1+2 | ✅ Documented |
| Credential Externalization | 2 days | Dev 1-2 | ✅ Documented |
| Connection Pooling | 1 day | Dev | ✅ Documented |
| Structured Logging | 3 days | Dev 1+2 + QA | ✅ Documented |
| **Phase 1 Total** | **11 days** | **2 dev** | |

### Phase 2: Spring Boot Migration (13 days)
- Spring Boot Setup: 1 day
- JPA Entities: 4 days
- Repositories: 3 days
- Controllers: 3 days
- Validation: 2 days

### Phase 3: Containerization (6 days)
- Docker: 2 days
- Multi-stage: 1 day
- Health Checks: 1 day
- App Insights: 2 days

### Phase 4: IaC & CI/CD (8 days)
- Bicep: 2 days
- GitHub Actions: 3 days
- Progressive Deploy: 2 days
- Monitoring: 1 day

### Phase 5: Frontend & Integration (8 days) — *Parallel with Phase 4*
- React Scaffold: 2 days
- BFF: 3 days
- Entra ID: 2 days
- Static Web Apps: 1 day

**Total: ~45 developer-days (6 weeks for 2 developers, or 3 weeks for 3 developers)**

---

## 🚀 Quick Start Checklist

### Setup (Day 1)
- [ ] Read `.skills/README.md` (30 min)
- [ ] Skim `.instructions/copilot-prompts-library.md` (30 min)
- [ ] Clone SISTEMA-JAVA-MODERNIZADO locally
- [ ] Open first skill: `.skills/phase-1-security-hardening/fix-sql-injection-patterns.md`

### Phase 1 Execution (Weeks 1-2)
- [ ] **Monday-Friday Week 1**: SQL Injection fixes
  - Daily: Read skill → Copy Copilot prompt → Generate code → Test → Review → Commit
  - Friday: All 4 DAO files refactored, tests passing
  
- [ ] **Monday-Wednesday Week 2**: Credential externalization + pooling + logging
  - Parallel work: Dev 1 on credentials, Dev 2 on pooling
  - QA writing tests as code is committed
  - Friday: Phase 1 complete, all 4 security issues fixed

### Phase 2 Onward
- Repeat weekly pattern
- Use `.instructions/` guides consistently
- Update `.instructions/troubleshooting-common-issues.md` as you discover new issues

---

## 💡 Key Features of This Structure

✅ **Phase-by-Phase**: Each skill is 1-3 days, not weeks
✅ **Copilot-Ready**: Copy-paste prompts, pre-tested on real SISTEMA-JAVA code
✅ **Validation Built-In**: Every skill includes success criteria checklist
✅ **Parallel Work**: Phase 5 runs during Phase 4 (2-week savings)
✅ **Escalation Clear**: If stuck, documented troubleshooting path
✅ **Evidence-Linked**: All skills reference specific SISTEMA-JAVA lines (ClienteDAO.java:34, etc.)
✅ **Team-Friendly**: New developers can jump in mid-project using this playbook

---

## 📍 Files Status

### ✅ Completed
- `.skills/README.md` (master index, 5-phase overview)
- `.skills/phase-1-security-hardening/` (all 4 skills: SQL, creds, pooling, logging)
- `.instructions/README.md` (instructions index)
- `.instructions/copilot-prompts-library.md` (20+ Copilot prompts, all 5 phases)

### 🔲 Placeholder Templates (Ready to Expand)
- `.skills/phase-2-spring-boot-migration/` (5 skill files created, content TBD)
- `.skills/phase-3-containerization/` (4 skill files created, content TBD)
- `.skills/phase-4-iac-and-cicd/` (4 skill files created, content TBD)
- `.skills/phase-5-frontend-and-integration/` (4 skill files created, content TBD)
- `.instructions/testing-strategy-execution.md` (referenced, not yet written)
- `.instructions/security-checklist.md` (referenced, not yet written)
- `.instructions/code-review-standards.md` (referenced, not yet written)
- `.instructions/troubleshooting-common-issues.md` (referenced, not yet written)

### 🎯 Next Steps to Complete Framework
1. **Fill Phase 2-5 Skill Files**: Use same depth as Phase 1 (step-by-step, Copilot prompts, validation)
2. **Create Testing Strategy**: Unit/integration/E2E patterns, JUnit 5, Playwright
3. **Create Security Checklist**: Pre-commit, SQL injection, XSS, secrets, OWASP
4. **Create Code Review Standards**: SOLID, clean code, architecture patterns
5. **Create Troubleshooting Guide**: Common errors from Phase 1 execution

---

## 📖 How This Complements Existing Docs

**Docs Folder** (`docs/`):
- `sdd/` = **WHAT to build** (requirements, architecture, API contracts)
- `assessment/` = **WHY we're rebuilding** (risks, readiness, opportunities)

**Skills & Instructions** (`.skills/` + `.instructions/`):
- `.skills/` = **HOW to execute** (step-by-step playbook per task)
- `.instructions/` = **HOW to execute well** (patterns, checklists, troubleshooting)

**Together**:
```
Assessment (problem) → SDD (solution) → Skills (execution) → Instructions (quality)
```

---

## 🎓 Using This in a Presentation

Slide ideas:
1. **Assessment**: "Critical vulnerabilities found (22 SQL injection, 81 static fields)"
2. **Plan**: "11 days Phase 1 security hardening using SISTEMA-JAVA baseline"
3. **Skills**: "Each skill is 1-3 days with step-by-step guide + Copilot prompts"
4. **Live Demo**: "Copy a prompt from copilot-prompts-library.md, generate code in 2 minutes"
5. **Progress**: "Visual dashboard tracking: Phase 1 (11/11 days ✅), Phase 2 (0/13 days), ..."

---

## ❓ FAQ

**Q: Which files do I read first?**
A: `.skills/README.md` for overview, then the specific phase folder.

**Q: Where do I copy Copilot prompts?**
A: `.instructions/copilot-prompts-library.md` — organized by phase.

**Q: My code doesn't compile, what do I do?**
A: Check `.instructions/troubleshooting-common-issues.md` for your error.

**Q: Can multiple teams work on different phases?**
A: **No**, phases have dependencies (Phase 1 → Phase 2 → Phase 3/4 → Phase 5). But within a phase, you can parallelize skills.

**Q: How do I track progress?**
A: Each skill has a "Success Criteria" checkbox list. Update as you complete each skill.

**Q: What if a Copilot prompt doesn't work?**
A: Follow "Validation" section in the skill. If still broken, update the prompt and share fix with team.

---

## 🔗 Quick Links

| Need... | Location |
|---------|----------|
| Phase overview | `.skills/README.md` |
| SQL injection fix | `.skills/phase-1-security-hardening/fix-sql-injection-patterns.md` |
| Copilot prompts | `.instructions/copilot-prompts-library.md` |
| Testing patterns | `.instructions/testing-strategy-execution.md` |
| Security review | `.instructions/security-checklist.md` |
| Error help | `.instructions/troubleshooting-common-issues.md` |
| Requirements | `docs/sdd/02-requirements/functional-requirements.md` |
| Architecture | `docs/sdd/03-architecture/target-architecture.md` |
| Risk analysis | `docs/assessment/risks-and-mitigations.md` |
| Readiness score | `docs/assessment/migration-readiness-scorecard.md` |

---

**✨ Ready to execute! Each skill is designed for independent work, but all skills build toward the same 90-day goal. Good luck! 🚀**
