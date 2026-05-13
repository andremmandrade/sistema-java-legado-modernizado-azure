# Phase 4 Skill: OpenTelemetry Metrics & Autoscaling

**Effort**: ~2 days  
**Prerequisite**: 
- Phase 3 complete (OpenTelemetry tracing enabled and sending to Azure Monitor)
- Services deployed and healthy in Container Apps

**Deliverable**: Services autoscaling based on CPU/memory/custom metrics collected via OpenTelemetry; alerts configured for error rates and latency

---

## Overview

In Phase 3, we enabled **distributed tracing** (see requests flow across services). In Phase 4, we add **metrics collection** to enable operational visibility:

- CPU/Memory monitoring
- Request rate / latency tracking
- Error rate detection
- Custom business metrics
- Automatic Container Apps autoscaling

---

## Step 1: Add Metrics Dependencies to pom.xml

```xml
<!-- Micrometer (Spring Boot metrics bridge) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>

<!-- OpenTelemetry Prometheus exporter (for custom metrics) -->
<dependency>
    <groupId>io.opentelemetry.exporter</groupId>
    <artifactId>opentelemetry-exporter-prometheus</artifactId>
    <version>0.45.0</version>
</dependency>

<!-- OpenTelemetry metrics bridge for Micrometer -->
<dependency>
    <groupId>io.opentelemetry.instrumentation</groupId>
    <artifactId>opentelemetry-micrometer-bridge</artifactId>
    <version>0.2.0</version>
</dependency>
```

---

## Step 2: Enable Metrics in application.properties

```properties
# Actuator: Expose health and metrics endpoints
management.endpoints.web.exposure.include=health,metrics,prometheus
management.endpoint.metrics.enabled=true

# OpenTelemetry Metrics (Phase 4)
otel.metrics.exporter=prometheus
otel.exporter.prometheus.port=9090
otel.exporter.prometheus.host=0.0.0.0

# Micrometer/Prometheus metrics
management.metrics.enable.jvm=true
management.metrics.enable.process=true
management.metrics.enable.system=true
management.metrics.distribution.percentiles-histogram.http.server.requests=true

# Custom metrics for business logic
management.metrics.tags.service=${spring.application.name}
management.metrics.tags.environment=${ENVIRONMENT:local}
```

---

## Step 3: Create Custom Business Metrics

Add to each service (e.g., `ClienteService.java`):

```java
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Counter;
import org.springframework.stereotype.Service;

@Service
public class ClienteService {
    
    private final MeterRegistry meterRegistry;
    private final Counter clienteCreatedCounter;
    private final Counter clienteDeletedCounter;
    
    public ClienteService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // Define custom metrics
        this.clienteCreatedCounter = Counter.builder("cliente.created")
            .description("Total clientes created")
            .register(meterRegistry);
            
        this.clienteDeletedCounter = Counter.builder("cliente.deleted")
            .description("Total clientes deleted")
            .register(meterRegistry);
    }
    
    public Cliente create(Cliente cliente) {
        // Business logic
        Cliente saved = repository.save(cliente);
        
        // Record metric
        clienteCreatedCounter.increment();
        
        // Optional: Record business data
        meterRegistry.gauge("cliente.count", repository::count);
        
        return saved;
    }
    
    public void delete(Long id) {
        // Business logic
        repository.deleteById(id);
        
        // Record metric
        clienteDeletedCounter.increment();
    }
}
```

---

## Step 4: Configure Azure Container Apps Autoscaling

### Add Autoscale Rules via Bicep

```bicep
// container-apps.bicep
resource containerAppScaleRule 'Microsoft.App/containerApps@2023-04-01-preview' = {
  name: 'cliente-service'
  properties: {
    template: {
      containers: [
        {
          name: 'cliente-service'
          image: containerImage
          resources: {
            cpu: '0.5'
            memory: '1.0Gi'
          }
        }
      ]
      scale: {
        minReplicas: 2  // Always run 2 instances
        maxReplicas: 10 // Scale up to 10
        rules: [
          // CPU-based scaling
          {
            name: 'cpu-scaling'
            custom: {
              query: 'container_cpu_usage_seconds_total{pod_name=~"cliente-service.*"}'
              threshold: '0.75'  // 75% CPU
              type: 'Throughput'
            }
            weight: 1
          }
          // Memory-based scaling
          {
            name: 'memory-scaling'
            custom: {
              query: 'container_memory_working_set_bytes{pod_name=~"cliente-service.*"}'
              threshold: '800000000'  // 800MB
              type: 'Throughput'
            }
            weight: 1
          }
          // Request latency scaling
          {
            name: 'latency-scaling'
            custom: {
              query: 'http_request_duration_seconds_bucket{service="cliente-service"}'
              threshold: '500'  // milliseconds
              type: 'Throughput'
            }
            weight: 1
          }
          // Request rate scaling
          {
            name: 'request-rate'
            httpScaling: {
              metadata: {
                concurrentRequests: '100'  // Scale if 100+ concurrent requests
              }
            }
            weight: 2
          }
        ]
      }
    }
  }
}
```

### Alternative: Azure Portal Configuration

1. **Container Apps** → Select service → **Scale** → **Scale rules**
2. Add Rule:
   - **Metric**: CPU Usage
   - **Threshold**: 75%
   - **Min replicas**: 2
   - **Max replicas**: 10
3. Click **Create**

---

## Step 5: Configure Azure Monitor Alerts

### Create Alert for Error Rate

```bicep
// monitoring.bicep
resource errorRateAlert 'Microsoft.Insights/metricAlerts@2018-03-01' = {
  name: 'cliente-service-errors'
  location: 'global'
  properties: {
    description: 'Alert when error rate exceeds 5%'
    scopes: [
      appInsights.id
    ]
    criteria: {
      'odata.type': 'Microsoft.Azure.Monitor.MultipleResourceMultipleMetricCriteria'
      allOf: [
        {
          name: 'error_rate'
          metricName: 'requests/failed'
          operator: 'GreaterThan'
          threshold: 5  // 5% of requests
          timeAggregation: 'Total'
          dimensions: [
            {
              name: 'service'
              operator: 'Include'
              values: ['cliente-service']
            }
          ]
        }
      ]
    }
    actions: [
      {
        actionGroupId: actionGroup.id
      }
    ]
    enabled: true
    windowSize: 'PT5M'  // 5 minute window
    evaluationFrequency: 'PT1M'  // Check every 1 minute
  }
}
```

### Create Alert for High Latency

```bicep
resource latencyAlert 'Microsoft.Insights/metricAlerts@2018-03-01' = {
  name: 'cliente-service-latency'
  location: 'global'
  properties: {
    description: 'Alert when p99 latency exceeds 500ms'
    scopes: [
      appInsights.id
    ]
    criteria: {
      'odata.type': 'Microsoft.Azure.Monitor.MultipleResourceMultipleMetricCriteria'
      allOf: [
        {
          name: 'latency_p99'
          metricName: 'requests/duration'
          operator: 'GreaterThan'
          threshold: 500  // milliseconds
          timeAggregation: 'Percentile99'
          dimensions: [
            {
              name: 'service'
              operator: 'Include'
              values: ['cliente-service']
            }
          ]
        }
      ]
    }
    actions: [
      {
        actionGroupId: actionGroup.id
      }
    ]
    enabled: true
    windowSize: 'PT5M'
    evaluationFrequency: 'PT1M'
  }
}
```

---

## Step 6: Verify Metrics Locally

### Test 1: Access Prometheus endpoint

```bash
# Start service
mvn spring-boot:run

# Query metrics endpoint
curl http://localhost:8081/actuator/metrics

# Query specific metric
curl http://localhost:8081/actuator/metrics/http.server.requests

# Prometheus format (used by Azure)
curl http://localhost:9090/metrics
```

### Expected Output
```
# HELP http_server_requests_seconds HTTP requests.
# TYPE http_server_requests_seconds histogram
http_server_requests_seconds_bucket{le="0.5", service="cliente-service"} 45
http_server_requests_seconds_bucket{le="1.0", service="cliente-service"} 98
http_server_requests_seconds_bucket{le="2.5", service="cliente-service"} 102
http_server_requests_seconds_bucket{le="+Inf", service="cliente-service"} 105
http_server_requests_seconds_count{service="cliente-service"} 105
http_server_requests_seconds_sum{service="cliente-service"} 123.456
```

### Test 2: Generate load and check scaling

```bash
# In Terminal 1: Monitor scaling decisions
watch -n 1 'az containerapp replica list --name cliente-service --resource-group $RG | grep replica'

# In Terminal 2: Generate load
for i in {1..1000}; do curl http://cliente-service/api/clientes; done

# Expected: Replica count increases from 2 → 4 → 8 based on metrics
```

---

## Step 7: Monitor Autoscaling in Azure Portal

### View Autoscaling Activity

1. **Azure Portal** → **Container Apps** → Select service → **Scale**
2. See **Current replica count** and **Autoscaling history**
3. **Metrics** tab shows CPU, Memory, Request Rate over time

### Create Dashboard

```bicep
resource dashboard 'Microsoft.Portal/dashboards@2020-09-01-preview' = {
  name: 'sistema-java-monitoring'
  location: resourceGroup().location
  properties: {
    lenses: {
      '0': {
        order: 0
        parts: {
          '0': {
            position: { x: 0, y: 0, colSpan: 6, rowSpan: 4 }
            metadata: {
              type: 'Extension/Microsoft_Azure_Monitoring/PartType/MetricsChartPart'
              inputs: [
                {
                  name: 'resourceId'
                  value: appInsights.id
                }
                {
                  name: 'metrics'
                  value: [
                    {
                      resourceId: appInsights.id
                      metricName: 'requests/count'
                    }
                  ]
                }
              ]
            }
          }
          // Add more chart parts for latency, errors, etc.
        }
      }
    }
  }
}
```

---

## Validation Checklist

### Code Changes
- [ ] Spring Boot Actuator added to pom.xml
- [ ] Prometheus metrics exporter configured in application.properties
- [ ] Custom metrics created in service classes (cliente.created, cliente.deleted, etc.)
- [ ] Business logic increments counters on CRUD operations

### Runtime Verification
- [ ] Local: `curl http://localhost:8081/actuator/metrics` returns 200
- [ ] Local: `curl http://localhost:9090/metrics` shows Prometheus format
- [ ] Local: Metrics include service name tag
- [ ] Azure Portal: Container Apps → Metrics shows CPU, Memory, Request Rate
- [ ] Azure Portal: Autoscale rules exist and show execution history

### Autoscaling Verification
- [ ] Generate load with ab or JMeter
- [ ] Replica count increases automatically (2 → 4 → 8)
- [ ] Errors/latency metrics trigger alerts (if configured)
- [ ] Scale-down happens after load stops (5-10 minute delay expected)

---

## Performance Impact

**Memory**: +30-50MB per instance (acceptable)  
**CPU**: < 1% overhead (negligible)  
**Startup**: + 100-200ms (acceptable)

---

## Troubleshooting

### Problem: Metrics not appearing in Azure Portal

**Check 1**: Metrics endpoint accessible
```bash
curl http://localhost:8081/actuator/metrics -H "Accept: application/json"
```

**Check 2**: Container Apps metrics collection enabled
```bash
az monitor metrics list --resource $CONTAINER_APP_ID
```

**Check 3**: Wait 2-3 minutes for first metrics to appear

### Problem: Autoscaling not triggering

**Check 1**: Min/max replicas configured correctly
```bash
az containerapp show --name $APP --resource-group $RG | grep -A 5 scale
```

**Check 2**: Metrics threshold too high (adjust downward)

---

## What's Next (Phase 5)

1. **Frontend Tracing**: Correlate React SPA requests with backend metrics
2. **Custom SLOs**: Define and monitor Service Level Objectives (e.g., p99 latency < 100ms)
3. **Cost Optimization**: Analyze metrics to rightsize CPU/memory allocations

---

## Copilot Prompt (Ready to Use)

```
I have Spring Boot 3.2 microservices with OpenTelemetry tracing enabled in Phase 3.
I need to add metrics collection and autoscaling for Phase 4.

Requirements:
- Add Spring Boot Actuator and OpenTelemetry Prometheus exporter dependencies
- Configure Micrometer metrics with custom counters for business operations (e.g., cliente.created, cliente.deleted)
- Generate Bicep code for Container Apps autoscaling rules (CPU, memory, request rate)
- Create Azure Monitor alert rules for error rate > 5% and latency p99 > 500ms
- Include local testing example to verify metrics endpoint

Generate production-ready code with all dependencies, configurations, and Bicep templates.
```

**Expected Output**: pom.xml changes, application.properties, service metrics code, Bicep autoscaling rules, alert definitions

---

## References

- [ADR-0003: Observability Strategy](../../docs/sdd/09-adr/ADR-0003-observability-strategy.md)
- [Phase 3: OpenTelemetry Tracing](../phase-3-containerization/enable-opentelemetry-azure-monitor.md)
- [Spring Boot Actuator](https://spring.io/guides/gs/actuator-service/)
- [OpenTelemetry Metrics](https://opentelemetry.io/docs/instrumentation/java/metrics/)
- [Azure Container Apps Autoscaling](https://learn.microsoft.com/en-us/azure/container-apps/scale-app)
- [Azure Monitor Alerts](https://learn.microsoft.com/en-us/azure/azure-monitor/alerts/alerts-overview)
