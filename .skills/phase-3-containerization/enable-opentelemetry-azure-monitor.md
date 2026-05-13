# Phase 3 Skill: Enable OpenTelemetry with Azure Monitor

**Effort**: ~2 days  
**Prerequisite**: 
- Phase 1 complete (structured logging in place)
- Phase 2 complete (Spring Boot project with OpenTelemetry dependency already added)
- Phase 3a-c complete (Dockerfiles, health checks deployed)

**Deliverable**: All domain services sending distributed traces to Azure Monitor with automatic correlation IDs

---

## Overview

In Phase 2, we added the OpenTelemetry library to `pom.xml`. Now in Phase 3, we **enable the Azure Monitor exporter and auto-instrumentation** to start collecting distributed traces across all microservices.

**Why This Phase?**
- SLF4J logs alone cannot correlate requests across microservices
- OpenTelemetry adds automatic correlation IDs (trace_id) to all logs and spans
- Container Apps deployment is the perfect time to enable cloud-native observability
- See [ADR-0003: Observability Strategy](../../docs/sdd/09-adr/ADR-0003-observability-strategy.md) for detailed rationale

**What Gets Enabled**:
- ✅ Automatic HTTP request tracing
- ✅ JDBC query tracing  
- ✅ Spring Framework instrumentation
- ✅ Correlation IDs in all logs
- ✅ Traces sent to Azure Monitor Portal
- ✅ Latency/error metrics per service

---

## Step 1: Add OpenTelemetry Dependencies to pom.xml

### Current State (Phase 2)
```xml
<!-- Phase 2: Just the API, no exporter -->
<dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-api</artifactId>
    <version>1.32.0</version>
</dependency>
```

### Add in Phase 3

```xml
<!-- OpenTelemetry SDK (enables tracing) -->
<dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-sdk</artifactId>
    <version>1.32.0</version>
</dependency>

<!-- Azure Monitor Exporter -->
<dependency>
    <groupId>io.opentelemetry.exporter</groupId>
    <artifactId>opentelemetry-exporter-azuremonitor</artifactId>
    <version>1.0.0</version>
</dependency>

<!-- Auto-instrumentation for Spring, HTTP, JDBC -->
<dependency>
    <groupId>io.opentelemetry.instrumentation</groupId>
    <artifactId>opentelemetry-spring-web-3.1</artifactId>
    <version>2.0.0</version>
</dependency>

<dependency>
    <groupId>io.opentelemetry.instrumentation</groupId>
    <artifactId>opentelemetry-instrumentation-spring-web-3.1</artifactId>
    <version>2.0.0</version>
</dependency>

<dependency>
    <groupId>io.opentelemetry.instrumentation</groupId>
    <artifactId>opentelemetry-instrumentation-jdbc</artifactId>
    <version>2.0.0</version>
</dependency>

<!-- Micrometer integration for Spring Boot metrics -->
<dependency>
    <groupId>io.opentelemetry.instrumentation</groupId>
    <artifactId>opentelemetry-micrometer-bridge</artifactId>
    <version>0.2.0</version>
</dependency>
```

---

## Step 2: Configure OpenTelemetry in application.properties

Create or update `src/main/resources/application.properties`:

```properties
# OpenTelemetry Configuration
otel.service.name=${spring.application.name}
otel.service.version=1.0.0

# Exporter: Send traces to Azure Monitor
otel.traces.exporter=azuremonitor
otel.metrics.exporter=none  # Phase 4: enable for metrics

# Azure Monitor Connection
otel.exporter.azuremonitor.connection.string=${APPLICATIONINSIGHTS_CONNECTION_STRING}

# Sampling: Trace 100% during Phase 3 (Phase 4 will add sampling for cost control)
otel.traces.sampler=always_on

# Propagation: Use W3C Trace Context (standard for distributed tracing)
otel.propagators=tracecontext,baggage

# Logging: Add trace context to SLF4J logs
otel.sdk.disabled=false
spring.jpa.properties.hibernate.generate_statistics=true
```

### Environment Variable Setup

Set `APPLICATIONINSIGHTS_CONNECTION_STRING` in:
- **Local Development**: `.env` file (git-ignored)
  ```
  APPLICATIONINSIGHTS_CONNECTION_STRING=InstrumentationKey=xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx;IngestionEndpoint=https://westus2-0.in.applicationinsights.azure.com/
  ```

- **Azure Container Apps**: Set via Azure Portal or Bicep
  ```bicep
  env: [
    {
      name: 'APPLICATIONINSIGHTS_CONNECTION_STRING'
      value: appInsights.outputs.connectionString
    }
  ]
  ```

---

## Step 3: Configure SLF4J + OpenTelemetry Context

Update `src/main/resources/logback.xml` to include trace context:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <property name="LOG_PATTERN" value="%d{ISO8601} [%X{trace_id}] %-5level %logger{36} - %msg%n"/>
    
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>${LOG_PATTERN}</pattern>
        </encoder>
    </appender>

    <appender name="JSON" class="ch.qos.logback.core.ConsoleAppender">
        <encoder class="net.logstash.logback.encoder.LogstashEncoder">
            <customFields>{"service": "${spring.application.name}", "version": "1.0.0"}</customFields>
            <includeContext>true</includeContext>
            <includeMdcKeyName>trace_id</includeMdcKeyName>
        </encoder>
    </appender>

    <root level="INFO">
        <appender-ref ref="JSON"/>
    </root>
</configuration>
```

**Note**: OpenTelemetry will automatically inject `trace_id` into logs. Logs will appear in Azure Monitor with correlation to traces.

---

## Step 4: Verify in Local Development

### Test 1: Generate a trace locally

```bash
# Terminal 1: Start cliente-service
cd cliente-service
mvn spring-boot:run

# Terminal 2: Make a request
curl http://localhost:8081/api/clientes

# Check console output - should see trace_id in logs:
# 2026-05-13T14:30:45.123Z [trace_id=abc123xyz789] INFO ClienteService - Loading cliente
```

### Test 2: Check logs include trace context

```bash
# Look for trace_id in logs
grep trace_id logs/cliente-service.log | head -5

# Expected output:
# 2026-05-13T14:30:45.123Z [trace_id=abc123xyz789] INFO ClienteService - GET /api/clientes completed
# 2026-05-13T14:30:45.450Z [trace_id=abc123xyz789] DEBUG PostgreSQL - SELECT * FROM cliente
# 2026-05-13T14:30:45.789Z [trace_id=abc123xyz789] INFO ClienteService - Response 200 in 666ms
```

### Test 3: Verify no errors in startup

```bash
# Should NOT see these errors:
# "ERROR ... OpenTelemetry exporter failed"
# "ERROR ... Azure Monitor connection failed"

# DO see these messages (or similar):
# "INFO ... Starting ClienteService"
# "INFO ... OpenTelemetry Exporter initialized"
```

---

## Step 5: Deploy to Azure Container Apps

### Add to Bicep/ARM Template

```bicep
// container-apps.bicep
param appInsightsConnectionString string

resource containerApp 'Microsoft.App/containerApps@2023-04-01-preview' = {
  name: 'cliente-service'
  location: resourceGroup().location
  properties: {
    environmentId: containerAppEnv.id
    template: {
      containers: [
        {
          name: 'cliente-service'
          image: '${containerRegistryUrl}/cliente-service:${imageTag}'
          env: [
            {
              name: 'APPLICATIONINSIGHTS_CONNECTION_STRING'
              value: appInsightsConnectionString
            }
            {
              name: 'SPRING_PROFILES_ACTIVE'
              value: 'azure'
            }
            {
              name: 'OTEL_TRACES_EXPORTER'
              value: 'azuremonitor'
            }
          ]
          resources: {
            cpu: '0.5'
            memory: '1.0Gi'
          }
        }
      ]
    }
  }
}
```

### GitHub Actions Deployment

```yaml
# .github/workflows/deploy-cliente.yml
env:
  OTEL_TRACES_EXPORTER: azuremonitor
  APPLICATIONINSIGHTS_CONNECTION_STRING: ${{ secrets.APP_INSIGHTS_CONNECTION_STRING }}

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - name: Deploy to Container Apps
        run: |
          az containerapp update \
            --name cliente-service \
            --resource-group ${{ secrets.AZURE_RG }} \
            --image ${{ env.REGISTRY }}/${{ env.IMAGE }}:${{ github.sha }} \
            --set-env-vars APPLICATIONINSIGHTS_CONNECTION_STRING=${{ secrets.APP_INSIGHTS_CONNECTION_STRING }}
```

---

## Step 6: Monitor Traces in Azure Portal

### View Traces

1. **Azure Portal** → Application Insights resource → **Investigate** → **Distributed Tracing**
2. Click on any trace to see:
   - Request timeline (start → end)
   - All called services (Cliente Service → Supplier Service → Database)
   - Latency per service
   - Errors/exceptions with full context

### Example Trace Flow

```
GET /api/clientes/123  (trace_id: abc123xyz789)
├─ Cliente Service    500ms ✅
│  ├─ SELECT cliente BY id  50ms
│  ├─ GET /supplier-service/2  200ms
│  │  └─ Supplier Service
│  │     ├─ SELECT fornecedor BY id  30ms
│  │     └─ Return 200  ✅
│  └─ Return 200 to client
└─ Browser: 550ms total
```

**Portal shows**: All requests with same trace_id correlated, latency per hop, errors highlighted.

---

## Validation Checklist

### Code Changes
- [ ] All microservices have OpenTelemetry dependencies added to pom.xml
- [ ] `application.properties` includes OTEL_ configuration
- [ ] `logback.xml` includes trace context pattern
- [ ] APPLICATIONINSIGHTS_CONNECTION_STRING set in Azure Container Apps

### Runtime Verification
- [ ] Local: Service starts without OpenTelemetry errors
- [ ] Local: Logs contain `trace_id` field
- [ ] Local: `curl http://localhost:8081/api/clientes` generates trace
- [ ] Azure: Service deployed and healthy in Container Apps
- [ ] Azure Portal: Traces appear under **Distributed Tracing** within 2 minutes
- [ ] Azure Portal: Clicking a trace shows complete request timeline with all services

### Performance Check
- [ ] Service startup time unchanged (+ < 500ms acceptable)
- [ ] Memory usage: + 20-30MB acceptable
- [ ] Trace latency: < 100ms (acceptable background overhead)

---

## Troubleshooting

### Problem: No traces appear in Azure Portal

**Check 1**: Connection string valid
```bash
# Verify env var is set
docker inspect cliente-service | grep APPLICATIONINSIGHTS_CONNECTION_STRING
```

**Check 2**: Application Insights resource exists
```bash
az applicationinsights show --resource-group $RG --name $APP_INSIGHTS
```

**Check 3**: Container Apps can reach Azure
```bash
# From Container Apps shell:
curl https://dc.services.visualstudio.com/api/ping  # Should return 200
```

### Problem: Trace context not in logs

**Cause**: Logback pattern doesn't include `%X{trace_id}`

**Fix**:
```xml
<!-- WRONG -->
<pattern>%d %level %logger - %msg%n</pattern>

<!-- CORRECT -->
<pattern>%d [%X{trace_id}] %level %logger - %msg%n</pattern>
```

### Problem: High latency in traces

**Cause**: Sampling set to `always_on` (100%)

**Fix** (Phase 4):
```properties
otel.traces.sampler=parentbased_traceidratio
otel.traces.sampler.arg=0.1  # Sample 10% instead
```

---

## What's Next (Phase 4)

After Phase 3 OpenTelemetry is stable:

1. **Add Metrics** (Phase 4)
   - Enable Prometheus metrics exporter
   - Configure Container Apps autoscaling based on CPU/memory/custom metrics

2. **Add Alerts** (Phase 4)
   - Set thresholds for error rates, latency SLOs
   - Configure paging for on-call

3. **Frontend Tracing** (Phase 5)
   - Correlate React SPA requests with backend traces
   - Trace user workflows end-to-end

---

## Copilot Prompt (Ready to Use)

```
I have a Spring Boot 3.2 microservice that already includes OpenTelemetry API dependency.
I need to enable OpenTelemetry tracing with Azure Monitor exporter for Phase 3 containerization.

Requirements:
- Add OpenTelemetry SDK, Azure Monitor exporter, and Spring/JDBC auto-instrumentation dependencies to pom.xml
- Configure application.properties with OTEL_TRACES_EXPORTER=azuremonitor
- Update logback.xml to include trace_id in log patterns
- Generate a test endpoint that shows trace_id in logs
- Include Dockerfile environment variables for APPLICATIONINSIGHTS_CONNECTION_STRING

Generate a complete, production-ready example with all code changes needed.
```

**Expected Output**: pom.xml changes, application.properties config, logback.xml update, test controller, Docker env setup

---

## References

- [ADR-0003: Observability Strategy](../../docs/sdd/09-adr/ADR-0003-observability-strategy.md)
- [Phase 1: Structured Logging](../phase-1-security-hardening/implement-structured-logging.md)
- [Phase 2: Spring Boot Setup](../phase-2-spring-boot-migration/setup-spring-boot-project.md)
- [OpenTelemetry Documentation](https://opentelemetry.io/docs/instrumentation/java/)
- [Azure Monitor Exporter](https://github.com/open-telemetry/opentelemetry-java-contrib/tree/main/azure-monitor-exporter)
