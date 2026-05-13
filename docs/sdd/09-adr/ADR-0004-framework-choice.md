# ADR-0004: Framework Choice - Spring Boot 3.x vs Quarkus 3.x

**Status**: Proposed  
**Date**: May 13, 2026  
**Decider**: Architecture Team  
**Affects**: Phase 2 (Spring Boot Migration) and beyond  

---

## Context

The legacy SISTEMA-JAVA application must be modernized from monolithic Swing desktop to cloud-native microservices. The choice of Java framework significantly impacts:
- Development velocity (time-to-market)
- Operational efficiency (cloud costs)
- Team productivity (developer experience)
- Deployment characteristics (cold start, memory, startup time)

**Two Frameworks Evaluated**:

| Characteristic | Spring Boot 3.2 LTS | Quarkus 3.2 LTS |
|---|---|---|
| **Maturity** | 10+ years, battle-tested | 5 years, rapidly improving |
| **Community Size** | ⭐⭐⭐⭐⭐ Massive | ⭐⭐⭐ Growing |
| **Documentation** | ⭐⭐⭐⭐⭐ Excellent | ⭐⭐⭐ Good |
| **Library Ecosystem** | ~10,000+ libraries | ~1,000+ libraries |
| **Startup Time (JVM)** | 3-5 seconds | 0.2-0.5 seconds |
| **Memory Usage (JVM)** | 256-512 MB | 50-100 MB |
| **Native Image Support** | JVM only | Full (GraalVM) |
| **Cold Start (Native)** | N/A | 100-300ms, 10-20MB |
| **Performance (RPS)** | ~500-1000 RPS/GB | ~2000-4000 RPS/GB |
| **Learning Curve** | Easy (familiar) | Moderate (new patterns) |
| **Legacy Code Patterns** | Excellent coverage | Limited coverage |
| **Azure Container Apps Cost** | ~$0.10/core-hour | ~$0.02/core-hour (5x cheaper) |

---

## Decision

**Use Spring Boot 3.2 LTS for Phase 1-2 (Legacy Migration)**

**Migrate selected services to Quarkus in Phase 5 (Hybrid Approach)**

### Rationale

#### Phase 1-2: Spring Boot Recommended

**Why Spring Boot for SISTEMA-JAVA Modernization?**

1. **Better Legacy Code Patterns**
   - JPA/Hibernate mature for complex schemas (existing DB schema is non-trivial)
   - JDBC support, legacy integration patterns
   - Tons of community solutions for common legacy problems

2. **Massive Ecosystem**
   - ~10,000 libraries vs ~1,000 for Quarkus
   - If you need a library, Spring Boot has it
   - Reduces risk of "missing library" during critical migration

3. **Team Productivity**
   - Most Java developers know Spring Boot
   - Easier hiring/onboarding for modernization project
   - Faster development = faster migration = lower project cost

4. **Risk Mitigation**
   - Battle-tested framework (10+ years)
   - Familiar patterns reduce surprises
   - Better Stack Overflow answers (more common problems solved)

5. **Corporate Track Record**
   - Spring Boot is standard in enterprise Java
   - Reduces "new tech risk" argument in stakeholder conversations
   - Established support channels (Spring community, VMware support contracts)

**Cost Trade-off**:
- Spring Boot in Container Apps: ~$0.10/core-hour (acceptable)
- Quarkus: ~$0.02/core-hour (5x cheaper)
- **Early savings not worth delayed migration**

#### Phase 5: Hybrid Approach (Selective Quarkus)

**After Spring Boot foundation stable, migrate heavy services to Quarkus**:

```
Cliente Service    ━━━━━━━━━━━┓
                              ├─ BFF (Backend for Frontend)
Supplier Service  ━━━━━━━━━━━┛
                   ↑
                   └─ Run on Quarkus (lower traffic, cost optimized)

Employee Service  ━━━━━━━━━━━┓
                              ├─ Run on Spring Boot (main workload)
Product Service   ━━━━━━━━━━━┛

Analytics Service ━━━━━━━━━━━━ Run on Quarkus (batch processing, native image)
```

**Services to Migrate to Quarkus (Phase 5+)**:
- **Analytics Service**: Batch processing, GraalVM native image ideal
- **Webhook Listener**: High-scale async, cold start tolerance
- **Report Generator**: Stateless, low traffic, high cost/GB sensitivity
- **Legacy Importer**: One-off migrations, native compiled

**Services to Keep on Spring Boot**:
- **Cliente Service**: Core business logic, complex JPA relationships
- **BFF**: High traffic, complex business rules
- **Supplier Service**: Existing complex logic, many integrations

---

## Implementation Plan

### Phase 1-2: Pure Spring Boot

```xml
<!-- pom.xml -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.5</version>
</parent>

<!-- All 4 domain services: Spring Boot -->
<modules>
    <module>cliente-service</module>
    <module>fornecedor-service</module>
    <module>funcionario-service</module>
    <module>produto-service</module>
</modules>
```

### Phase 3: Both Frameworks Deployed

```
Azure Container Apps Environment
├── cliente-service (Spring Boot)
├── fornecedor-service (Spring Boot)
├── funcionario-service (Spring Boot)
├── produto-service (Spring Boot)
└── bff-service (Spring Boot)
    └─ Shared PostgreSQL
```

### Phase 5: Selective Quarkus Introduction

```
Azure Container Apps Environment
├── cliente-service (Spring Boot) ← Keep
├── fornecedor-service (Spring Boot) ← Keep
├── funcionario-service (Spring Boot) ← Keep
├── produto-service (Spring Boot) ← Keep
├── bff-service (Spring Boot) ← Keep
├── analytics-service (Quarkus) ← New, native image
├── webhook-service (Quarkus) ← Migrate if scale requires
└── report-service (Quarkus) ← Migrate for cost
    └─ Shared PostgreSQL (same as Spring Boot services)
```

---

## Consequences

### Using Spring Boot (Phases 1-4)

**Positive**:
✅ Familiar to most Java teams  
✅ Excellent documentation and community  
✅ Rich ecosystem (10k+ libraries)  
✅ Good for complex legacy patterns  
✅ Lower risk (battle-tested, proven)  
✅ Faster initial development  
✅ Better IDE support and tooling  

**Negative**:
❌ Higher cloud costs (256-512MB per instance)  
❌ Slower cold starts (5s vs 0.3s)  
❌ Not optimal for serverless (wasted memory)  
❌ Larger container images (~300-400MB)  
❌ Less suitable for batch workloads  

### Introducing Quarkus (Phase 5+)

**Positive**:
✅ 5x lower cloud costs (50-100MB vs 256-512MB)  
✅ Sub-second startup (good for autoscaling)  
✅ GraalVM native images (truly serverless)  
✅ Smaller container footprint  
✅ Better for stateless workloads  

**Negative**:
❌ Smaller library ecosystem  
❌ Team needs to learn Quarkus patterns  
❌ More limited legacy pattern support  
❌ Additional operational complexity (mixed frameworks)  

---

## Cost Analysis

### 12-Month Projection (100 concurrent users)

**Pure Spring Boot**:
```
4 services × 0.5 core × $0.10/hour × 730 hours = $146/month
+ 1 BFF × 1.0 core × $0.10/hour × 730 hours = $73/month
────────────────────────────────────────────────
Total: ~$220/month
```

**Spring Boot (Phase 1-4) + Quarkus (Phase 5)**:
```
Spring Boot: 5 services × $146 = $73/month
Quarkus:     3 services × 0.5 core × $0.02/hour × 730 hours = $22/month
────────────────────────────────────────────────────
Total: ~$95/month (57% savings)
```

**Break-even**: After month 3 of Quarkus migration, savings pay for migration effort.

---

## Spring Boot Configuration for Cloud Efficiency

Even with Spring Boot, optimize for Container Apps:

```properties
# application.properties (Cloud-optimized Spring Boot)

# Reduce memory footprint
server.tomcat.threads.max=10
server.tomcat.threads.min-spare=2
spring.jpa.properties.hibernate.jdbc.batch_size=10
spring.jpa.properties.hibernate.order_inserts=true

# Reduce startup time
spring.jpa.hibernate.ddl-auto=validate  # Don't run migrations at startup
spring.flyway.enabled=true              # Use Flyway instead
spring.flyway.baselineOnMigrate=true

# Metrics for autoscaling
management.endpoints.web.exposure.include=health,metrics,prometheus
```

Result: ~256MB baseline (still acceptable for Container Apps).

---

## Quarkus Configuration for Minimal Footprint

When migrating to Quarkus (Phase 5):

```properties
# application.properties (Quarkus minimal)

# Native image configuration
quarkus.native.enable-vm-inspect=false
quarkus.native.full-stack-traces=false

# Reduce footprint
quarkus.jpa.large-result-set-fetch-size=500
quarkus.datasource.jdbc.batch-size=20

# Result: ~50-100MB JVM, ~15-20MB native
```

---

## Migration Path (If Choosing Quarkus Later)

Not binding now, but possible:

**Step 1**: Write Spring Boot using Quarkus-compatible libraries
- Use JPA (not Hibernate-specific features)
- Use standard JAX-RS / Jakarta Servlet
- Avoid Spring-specific APIs where possible

**Step 2**: Phase 5 migration (Analytics Service as pilot)
```bash
# Create Quarkus project
mvn io.quarkus:quarkus-maven-plugin:create \
  -DprojectGroupId=com.sistema \
  -DprojectArtifactId=analytics-service \
  -Dextensions=rest-jackson,hibernate-orm-panache

# Port business logic
# Test with PostgreSQL TestContainers
# Deploy and monitor
```

**Step 3**: Expand to other low-traffic services if ROI proven

---

## Related Decisions

- **ADR-0001**: Hexagonal Architecture (works with both frameworks)
- **ADR-0002**: Azure Container Apps (supports both frameworks)
- **ADR-0003**: OpenTelemetry (framework-agnostic)

---

## Questions & Answers

**Q: Why not start with Quarkus if it's cheaper?**  
A: Early migration speed > long-term cost savings. Spring Boot team more productive now. Quarkus cost savings happen later (after Phase 4).

**Q: Can we switch from Spring Boot to Quarkus mid-project?**  
A: Yes, write API contracts in OpenAPI. Implementations are swappable. But plan Quarkus for Phase 5+, not mid-stream.

**Q: What if Quarkus becomes the new standard?**  
A: We're making hybrid bet: Spring Boot for stability, Quarkus for scale. Both coexist in Azure.

**Q: Does Azure recommend one over the other?**  
A: No official recommendation. Both certified. Quarkus popular for serverless workloads.

**Q: What about Spring Native / Spring GraalVM?**  
A: Available but not mature for complex JPA schemas. Quarkus better for native compilation.

---

## Timeline

- **Phase 1 (May 13-27)**: Spring Boot project generated (ready for Phase 2)
- **Phase 2 (May 27-Jun 16)**: Spring Boot services implemented
- **Phase 3 (Jun 16-30)**: Spring Boot services containerized, running in Container Apps
- **Phase 4 (Jul 1-15)**: CI/CD, monitoring, autoscaling (Spring Boot)
- **Phase 5 (Jul 15-31)**: Evaluate Quarkus for Analytics/Report services

---

## Sign-Off

- [ ] Tech Lead Review
- [ ] Team Skill Assessment (Spring Boot vs Quarkus knowledge)
- [ ] Cost Review (budget for potential Phase 5 migration)
- [ ] Architecture Review (framework-agnostic APIs)
