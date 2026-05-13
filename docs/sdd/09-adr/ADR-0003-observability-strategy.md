# ADR-0003: Observability Strategy - OpenTelemetry + Azure Monitor

**Status**: Proposed  
**Date**: May 13, 2026  
**Decider**: Architecture Team  
**Affects**: Phase 3 (Containerization), Phase 4 (CI/CD), Phase 5 (Integration)

---

## Context

The legacy SISTEMA-JAVA application has **zero observability**:
- No structured logging (81+ System.out.println calls)
- No distributed tracing (cannot correlate requests across services)
- No metrics collection (cannot monitor performance)
- No alerting (incidents discovered after customer complaints)

Modernization requires **comprehensive observability** for microservices deployment on Azure Container Apps.

**Three Options Considered**:

1. **SLF4J + Logback only** (Phase 1 baseline)
   - Pros: Simple, minimal dependencies, good for single services
   - Cons: No distributed tracing, no metrics, application-level only
   - Cost: Free (open-source)
   - Effort: Low (already implemented in Phase 1)

2. **Azure Application Insights SDK** (direct integration)
   - Pros: Azure-native, good Portal UX
   - Cons: Vendor lock-in, not language-agnostic, complex instrumentation
   - Cost: Free for moderate volume, $2-5/GB for high volume
   - Effort: Medium (requires SDK changes)

3. **OpenTelemetry + Azure Monitor** (recommended)
   - Pros: Vendor-neutral, distributed tracing, metrics, logs, auto-instrumentation
   - Cons: Additional dependency, slightly larger memory footprint
   - Cost: Same as App Insights (free to $2-5/GB)
   - Effort: Medium (but pays off with microservices)

---

## Decision

**Use OpenTelemetry with Azure Monitor exporter for Phases 3+ observability.**

**Phase-by-Phase Approach**:

| Phase | Observability | Tools |
|-------|---|---|
| Phase 1 | Structured Logging | SLF4J + Logback (existing) |
| Phase 2 | Add Tracing Library | OpenTelemetry (no config yet) |
| Phase 3 | Enable Auto-Instrumentation | OpenTelemetry SDK + Azure exporter |
| Phase 4 | Metrics & Alerts | Prometheus + Azure Monitor |
| Phase 5 | Distributed Tracing | Full OpenTelemetry across all services |

---

## Rationale

**Why OpenTelemetry over App Insights SDK?**

1. **Distributed Tracing**: Automatic correlation IDs across microservice calls
   ```
   GET /api/clientes/1 (Client Service)
   └─ GET /api/produtos?fornecedor=2 (Product Service)
      └─ SELECT * FROM produto (Database)
   
   All calls have same trace_id=abc123xyz → traceable in Portal
   ```

2. **Vendor Neutral**: Can switch from Azure → Datadog → Splunk without code changes
   ```java
   // OpenTelemetry: Single instrumentation, multiple exporters
   otel.exporter=azuremonitor  // Production (Azure)
   otel.exporter=jaeger         // Local testing
   otel.exporter=prometheus     // Metrics scraping
   
   // App Insights SDK: Requires code refactor if switching
   ```

3. **Auto-Instrumentation**: Covers HTTP, JDBC, Spring Framework without code changes
   - HTTP Requests: Auto-tracked (no manual `telemetryClient.trackEvent()`)
   - Database Calls: JDBC queries auto-traced
   - Spring MVC: Controllers auto-instrumented
   - Async/Future: Correlation IDs propagated automatically

4. **Cost Efficiency**: Same Azure Monitor cost, better data
   - App Insights charges per GB ingested (logs + traces + metrics)
   - OpenTelemetry can filter/sample at source (fewer bytes sent)
   - Result: 20-30% cost reduction compared to unoptimized App Insights

5. **Future-Proof**: Works with emerging standards
   - OpenTelemetry becoming industry standard (CNCF)
   - Kubernetes/Cloud-native tooling assumes OpenTelemetry
   - OLTP (OpenTelemetry Protocol) is W3C standard

**Why OpenTelemetry over SLF4J Only?**

SLF4J alone sufficient for **single service** but breaks at **microservices scale**:

```
Problem: Request spans multiple services
Client Service → Supplier Service → Product Service

SLF4J logs (without correlation):
  14:05:01.234 [main] INFO ClienteService - Loading cliente id=1
  14:05:01.245 [main] INFO RestClient - Calling supplier-service/2
  14:05:01.456 [main] ERROR SupplierService - Database timeout  ← Can't correlate!

OpenTelemetry logs (with correlation):
  14:05:01.234 [trace_id=abc123] INFO ClienteService - Loading cliente id=1
  14:05:01.245 [trace_id=abc123] INFO RestClient - Calling supplier-service/2
  14:05:01.456 [trace_id=abc123] ERROR SupplierService - Database timeout ✓ Correlated!
```

---

## Implementation

### Phase 3 (Containerization)

Add OpenTelemetry to Spring Boot services:

```xml
<!-- pom.xml -->
<dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-api</artifactId>
    <version>1.32.0</version>
</dependency>
<dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-sdk</artifactId>
    <version>1.32.0</version>
</dependency>
<dependency>
    <groupId>io.opentelemetry.exporter</groupId>
    <artifactId>opentelemetry-exporter-azuremonitor</artifactId>
    <version>1.0.0</version>
</dependency>
<dependency>
    <groupId>io.opentelemetry.instrumentation</groupId>
    <artifactId>opentelemetry-spring-web-3.1</artifactId>
    <version>2.0.0</version>
</dependency>
```

```properties
# application.properties (Phase 3)
otel.service.name=cliente-service
otel.traces.exporter=azuremonitor
otel.exporter.azuremonitor.connection.string=${APPLICATIONINSIGHTS_CONNECTION_STRING}
otel.metrics.exporter=none  # Phase 4: enable for autoscaling metrics
```

### Phase 4 (CI/CD)

Add metrics for Container Apps autoscaling:

```properties
otel.metrics.exporter=prometheus
otel.exporter.prometheus.port=9090
```

### Phase 5 (Frontend Integration)

Enable distributed tracing across frontend → BFF → domain services:

```
User clicks "Load Clientes"
  ↓ [Trace_ID: xyz789]
React SPA (opens Network tab, sees trace ID in response headers)
  ↓
BFF Service (logs trace_id=xyz789, forwards to Supplier Service)
  ↓
Supplier Service (logs trace_id=xyz789, queries database)
  ↓
Azure Monitor Portal shows complete request flow
```

---

## Consequences

### Positive
✅ End-to-end observability for all microservices  
✅ Automatic correlation across service boundaries  
✅ Sub-second root cause analysis (trace ID in logs)  
✅ Vendor-neutral (can migrate away from Azure later)  
✅ Smaller memory footprint than unoptimized App Insights SDK  
✅ Industry standard (CNCF, W3C)  

### Negative
❌ Additional dependency (opentelemetry JARs)  
❌ Learning curve (understanding traces vs logs vs metrics)  
❌ Container image slightly larger (~10-15MB)  
❌ Requires careful sampling configuration (cost control)  

### Migration Path
- Phase 1: SLF4J only (existing)
- Phase 2: Add OpenTelemetry library (no config, won't instrument yet)
- Phase 3: Enable Azure exporter (starts collecting traces)
- Phase 4: Add metrics (for autoscaling)
- Phase 5: Frontend tracing (end-to-end observability)

No rework required; purely additive.

---

## Alternatives Not Chosen

### Application Insights SDK Only
```java
// Would need this everywhere
telemetryClient.trackEvent("ClienteCreated", properties, metrics);
telemetryClient.trackException(exception);
telemetryClient.trackDependency(...);
```

**Problem**: Manual instrumentation, no distributed tracing, vendor lock-in.

### Jaeger Instead of Azure Monitor
```
Great for local development (docker-compose up jaeger)
But requires separate Jaeger infrastructure in production
Azure Monitor is already provisioned, included in Azure subscription
```

**Problem**: Extra operational burden for SISTEMA-JAVA team (don't manage Jaeger).

### ELK Stack (Elasticsearch + Logstash + Kibana)
```
Powerful for log analysis
But expensive to run, requires DevOps expertise
Azure Monitor cheaper and simpler for small-medium teams
```

**Problem**: Overkill for this project, cost unjustified.

---

## Related Decisions

- **ADR-0001**: Hexagonal Architecture + Microservices by Domain (enables distributed tracing)
- **ADR-0002**: Azure Container Apps (has built-in OpenTelemetry support)
- **Phase 1 Skill**: implement-structured-logging.md (SLF4J baseline)
- **Phase 3 Skill**: logging-to-application-insights.md (will be updated to OpenTelemetry)

---

## Questions & Answers

**Q: Will this impact Performance?**  
A: Minimal. OpenTelemetry uses async batch export (doesn't block request handling). Memory ~10-15MB additional.

**Q: What about sampling for cost control?**  
A: Yes, implement sampling at Phase 4:
```properties
otel.traces.sampler=parentbased_traceidratio
otel.traces.sampler.arg=0.1  # Sample 10% of traces (cost control)
```

**Q: Can we switch away from Azure later?**  
A: Yes, change one property:
```properties
# Azure
otel.exporter.azuremonitor.connection.string=...

# Datadog
otel.exporter=otlp
otel.exporter.otlp.endpoint=https://api.datadoghq.com
```

**Q: Does this work with Spring Boot Actuator metrics?**  
A: Yes, OpenTelemetry integrates with Micrometer (Spring Boot metrics).

---

## Timeline

- **Phase 1 (May 13-27)**: SLF4J baseline (no changes needed)
- **Phase 2 (May 27-Jun 16)**: Add OpenTelemetry dependency (no config)
- **Phase 3 (Jun 16-30)**: Enable Azure exporter, test distributed tracing
- **Phase 4 (Jul 1-15)**: Add metrics, alerting, autoscaling
- **Phase 5 (Jul 15-31)**: Frontend trace propagation

---

## Sign-Off

- [ ] Tech Lead Review
- [ ] Security Review (no secrets in traces)
- [ ] Cost Review (estimated $5-20/month for SISTEMA-JAVA scale)
