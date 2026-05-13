# Phase 5 Skill: OpenTelemetry Frontend Tracing

**Effort**: ~2 days  
**Prerequisite**: 
- Phase 4 complete (OpenTelemetry metrics and autoscaling working)
- React SPA scaffold created (Phase 5a)
- BFF service implemented (Phase 5b)
- Entra ID authentication in place (Phase 5c)

**Deliverable**: End-to-end distributed tracing from React user actions through BFF to domain services; trace IDs visible in Azure Monitor Portal

---

## Overview

**Phases 1-4**: Server-side tracing complete (backend services correlate requests)

**Phase 5**: Extend tracing to **frontend** (React SPA) to see complete user journeys:

```
User clicks "Load Clientes"
  ↓ (trace_id: xyz789)
React SPA (opens Network tab, sees X-Trace-ID header)
  ↓ (same trace_id)
BFF Service (logs with trace_id, forwards to ClienteService)
  ↓ (same trace_id)
ClienteService (processes, returns result)
  ↓ (same trace_id)
Azure Monitor Portal (shows complete 4-step trace with latency per hop)
```

---

## Step 1: Install OpenTelemetry in React SPA

Add to `package.json`:

```json
{
  "dependencies": {
    "@opentelemetry/api": "^1.7.0",
    "@opentelemetry/sdk-node": "^0.45.1",
    "@opentelemetry/auto-instrumentations-node": "^0.40.7",
    "@opentelemetry/sdk-trace-web": "^1.18.1",
    "@opentelemetry/instrumentation-fetch": "^0.48.0",
    "@opentelemetry/instrumentation-user-interaction": "^0.33.3",
    "@opentelemetry/exporter-trace-otlp-http": "^0.45.1",
    "@opentelemetry/resources": "^1.18.1",
    "@opentelemetry/semantic-conventions": "^1.18.1",
    "@opentelemetry/context-zone": "^1.18.1"
  }
}
```

Install:
```bash
npm install
```

---

## Step 2: Create OpenTelemetry Web Tracer

Create `src/lib/otel-setup.ts`:

```typescript
import { BasicTracerProvider, ConsoleSpanExporter, SimpleSpanProcessor } from '@opentelemetry/sdk-trace-web';
import { OTLPTraceExporter } from '@opentelemetry/exporter-trace-otlp-http';
import { Resource } from '@opentelemetry/resources';
import { SemanticResourceAttributes } from '@opentelemetry/semantic-conventions';
import { FetchInstrumentation } from '@opentelemetry/instrumentation-fetch';
import { UserInteractionInstrumentation } from '@opentelemetry/instrumentation-user-interaction';
import { registerInstrumentations } from '@opentelemetry/instrumentation';
import { W3CTraceContextPropagator } from '@opentelemetry/core';
import { CompositePropagator, defaultTextMapPropagator } from '@opentelemetry/core';

export function initializeOpenTelemetry() {
  const resource = Resource.default().merge(
    new Resource({
      [SemanticResourceAttributes.SERVICE_NAME]: 'cliente-spa',
      [SemanticResourceAttributes.SERVICE_VERSION]: '1.0.0',
      environment: process.env.NODE_ENV || 'development',
    }),
  );

  const tracerProvider = new BasicTracerProvider({
    resource: resource,
  });

  // Export to Azure Monitor via BFF proxy endpoint
  const exporter = new OTLPTraceExporter({
    url: process.env.REACT_APP_OTEL_EXPORTER_URL || 'http://localhost:3000/api/traces',
    headers: {
      'X-Service': 'cliente-spa',
    },
  });

  tracerProvider.addSpanProcessor(new SimpleSpanProcessor(exporter));

  // Console logging for development (remove in production)
  if (process.env.NODE_ENV === 'development') {
    tracerProvider.addSpanProcessor(new SimpleSpanProcessor(new ConsoleSpanExporter()));
  }

  // Auto-instrument HTTP fetch calls
  registerInstrumentations({
    instrumentations: [
      new FetchInstrumentation({
        propagateTraceHeaderCorsUrls: [/.*/],  // Propagate to all origins
      }),
      new UserInteractionInstrumentation({
        enabled: true,
      }),
    ],
  });

  // Set global trace provider
  require('@opentelemetry/api').trace.setGlobalTracerProvider(tracerProvider);
  
  // Propagate W3C Trace Context with BFF
  const propagator = new CompositePropagator({
    propagators: [new W3CTraceContextPropagator()],
  });
  defaultTextMapPropagator.setGlobalPropagator(propagator);
}
```

---

## Step 3: Initialize Tracer in React App

Update `src/main.tsx` (Vite) or `src/index.tsx` (Create React App):

```typescript
// main.tsx (Vite)
import { initializeOpenTelemetry } from './lib/otel-setup';
import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App';

// Initialize OpenTelemetry BEFORE rendering
initializeOpenTelemetry();

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
);
```

---

## Step 4: Create API Client with Trace Propagation

Update `src/lib/api-client.ts`:

```typescript
import { trace, context } from '@opentelemetry/api';

const tracer = trace.getTracer('cliente-spa-api');

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:3001/api';

export async function fetchClientes() {
  const span = tracer.startSpan('fetch-clientes');
  
  try {
    const response = await context.with(trace.setSpan(context.active(), span), async () => {
      const headers = new Headers();
      
      // Get current trace ID from OpenTelemetry context and add to headers
      const activeSpan = trace.getActiveSpan();
      if (activeSpan) {
        const traceId = activeSpan.spanContext().traceId;
        headers.set('X-Trace-ID', traceId);
      }

      return fetch(`${API_BASE_URL}/clientes`, { headers });
    });

    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`);
    }

    const data = await response.json();
    span.setStatus({ code: 0 });  // OK
    return data;
    
  } catch (error) {
    span.recordException(error as Error);
    throw error;
  } finally {
    span.end();
  }
}

export async function createCliente(cliente: any) {
  const span = tracer.startSpan('create-cliente');
  
  try {
    const headers = new Headers({
      'Content-Type': 'application/json',
      'X-Trace-ID': trace.getActiveSpan()?.spanContext().traceId || '',
    });

    const response = await fetch(`${API_BASE_URL}/clientes`, {
      method: 'POST',
      headers,
      body: JSON.stringify(cliente),
    });

    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`);
    }

    const data = await response.json();
    span.setStatus({ code: 0 });
    return data;
    
  } catch (error) {
    span.recordException(error as Error);
    throw error;
  } finally {
    span.end();
  }
}
```

---

## Step 5: Update BFF to Accept & Forward Trace IDs

Update BFF service (`bff-service/src/main/java/com/sistema/bff/ClienteController.java`):

```java
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpHeaders;
import io.opentelemetry.api.trace.Tracer;
import org.slf4j.MDC;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {
    
    private final ClienteServiceClient clienteServiceClient;
    private final Tracer tracer;
    
    @GetMapping
    public ResponseEntity<?> getClientes(
        @RequestHeader(value = "X-Trace-ID", required = false) String traceId,
        HttpServletRequest request
    ) {
        // Use trace ID from frontend, or let OpenTelemetry auto-generate
        if (traceId != null) {
            MDC.put("trace_id", traceId);  // Add to logs
        }
        
        try {
            // Forward trace ID to downstream service
            HttpHeaders headers = new HttpHeaders();
            if (traceId != null) {
                headers.set("X-Trace-ID", traceId);
            }
            
            // Call ClienteService with trace context
            var clientes = clienteServiceClient.getClientes(headers);
            return ResponseEntity.ok(clientes);
            
        } finally {
            MDC.remove("trace_id");
        }
    }
    
    @PostMapping
    public ResponseEntity<?> create(
        @RequestBody Cliente cliente,
        @RequestHeader(value = "X-Trace-ID", required = false) String traceId
    ) {
        if (traceId != null) {
            MDC.put("trace_id", traceId);
        }
        
        try {
            HttpHeaders headers = new HttpHeaders();
            if (traceId != null) {
                headers.set("X-Trace-ID", traceId);
            }
            
            var created = clienteServiceClient.create(cliente, headers);
            return ResponseEntity.status(201).body(created);
            
        } finally {
            MDC.remove("trace_id");
        }
    }
}
```

---

## Step 6: Update ClienteService to Accept Trace Headers

Update `ClienteService` to receive and log trace ID:

```java
import org.springframework.http.HttpHeaders;
import org.slf4j.MDC;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ClienteService {
    
    public List<Cliente> getClientes(HttpHeaders headers) {
        String traceId = headers.getFirst("X-Trace-ID");
        if (traceId != null) {
            MDC.put("trace_id", traceId);
        }
        
        try {
            log.info("Fetching all clientes");  // Will include trace_id automatically
            List<Cliente> clientes = repository.findAll();
            return clientes;
        } finally {
            MDC.remove("trace_id");
        }
    }
}
```

---

## Step 7: Configure BFF to Forward Traces to Azure Monitor

Update BFF `application.properties`:

```properties
# OpenTelemetry - Same as other services
otel.service.name=bff-service
otel.traces.exporter=azuremonitor
otel.exporter.azuremonitor.connection.string=${APPLICATIONINSIGHTS_CONNECTION_STRING}

# Accept headers from frontend
server.servlet.http.header.x-trace-id=enabled
```

---

## Step 8: Environment Variables

### Local Development (.env)

```
REACT_APP_API_URL=http://localhost:3001/api
REACT_APP_OTEL_EXPORTER_URL=http://localhost:3000/api/traces
```

### Azure Container Apps

```bicep
env: [
  {
    name: 'REACT_APP_API_URL'
    value: 'https://bff-service.internal/api'
  }
  {
    name: 'REACT_APP_OTEL_EXPORTER_URL'
    value: 'https://bff-service.internal/api/traces'
  }
]
```

---

## Step 9: Verify End-to-End Tracing Locally

### Test 1: Browser DevTools

```bash
# Start React dev server
npm start

# Open Browser DevTools → Network tab
# Click "Load Clientes" button
# Check Network tab - should see:
# - X-Trace-ID header in request
# - X-Trace-ID header in response
```

**Expected Headers**:
```
Request Headers:
  X-Trace-ID: abc123xyz789
  Traceparent: 00-abc123xyz789-0af7651916cd43dd-01

Response Headers:
  X-Trace-ID: abc123xyz789
```

### Test 2: Check logs include trace ID

```bash
# Terminal 1: Start BFF service
cd bff-service
mvn spring-boot:run

# Terminal 2: Start ClienteService
cd cliente-service
mvn spring-boot:run

# Terminal 3: Make request
curl -H "X-Trace-ID: test123" http://localhost:3001/api/clientes

# Check console output - should see:
# [test123] INFO ClienteService - Fetching all clientes
# [test123] DEBUG PostgreSQL - SELECT * FROM cliente
```

---

## Step 10: Monitor End-to-End Traces in Azure Portal

### View Complete Trace

1. **Azure Portal** → **Application Insights** → **Investigate** → **Distributed Tracing**
2. Filter by trace_id or search for specific user action
3. Click trace to see complete flow:

```
User Action: Click "Load Clientes"
├─ React SPA (fetch) - 50ms
│  └─ User Interaction Span
├─ BFF Service (GET /api/clientes) - 150ms
│  ├─ HTTP Handler - 20ms
│  └─ Forward to ClienteService
│     └─ RPC Call - 80ms
├─ ClienteService (Repository query) - 80ms
│  ├─ Database Query - 60ms
│  ├─ JSON Serialization - 15ms
│  └─ Response - 5ms
└─ Total Latency: 280ms
```

---

## Validation Checklist

### Code Changes
- [ ] OpenTelemetry dependencies added to `package.json`
- [ ] `otel-setup.ts` created with tracer initialization
- [ ] Tracer imported and initialized in `main.tsx`
- [ ] API client includes X-Trace-ID header propagation
- [ ] BFF controller accepts and logs X-Trace-ID
- [ ] ClienteService receives trace ID from BFF

### Runtime Verification
- [ ] Local: React app starts without errors
- [ ] Local: Browser DevTools shows X-Trace-ID in Network tab
- [ ] Local: Logs show `[trace_id=...]` format
- [ ] Azure: Traces appear in Application Insights within 2 minutes
- [ ] Azure: Trace shows complete flow (React → BFF → Service → Database)
- [ ] Azure: Latency breakdown per service visible

### Performance Check
- [ ] React app startup time: + < 1 second acceptable
- [ ] React bundle size: + 100-150KB acceptable (gzipped)
- [ ] Trace overhead: < 50ms per request acceptable

---

## Troubleshooting

### Problem: Traces not appearing in Azure Portal

**Check 1**: OTEL_EXPORTER_URL accessible
```bash
curl $REACT_APP_OTEL_EXPORTER_URL -X POST -H "Content-Type: application/json" \
  -d '{"resourceSpans":[]}'
```

**Check 2**: X-Trace-ID header present in requests
```bash
# Browser DevTools → Network → Click request → Headers
# Look for: X-Trace-ID: abc123...
```

### Problem: CORS error in browser console

**Fix**: Update BFF CORS configuration
```java
@Configuration
public class CorsConfig {
  @Bean
  public WebMvcConfigurer corsConfigurer() {
    return new WebMvcConfigurer() {
      @Override
      public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
          .allowedOrigins("http://localhost:3000", "https://*.azurestaticapps.net")
          .allowedHeaders("*")
          .allowCredentials(true);
      }
    };
  }
}
```

### Problem: Trace context not propagating to backend

**Check**: X-Trace-ID in BFF handler
```java
@GetMapping
public void handler(HttpServletRequest request) {
  String traceId = request.getHeader("X-Trace-ID");
  log.info("Trace ID from frontend: {}", traceId);  // Should print value
}
```

---

## What's Next (Post Phase 5)

1. **User Session Tracking**: Correlation between user login and all their API calls
2. **Performance Baselines**: Establish SLOs (p99 < 100ms, error rate < 0.1%)
3. **Custom Dashboards**: Create Workbooks in Azure Monitor for business metrics

---

## Copilot Prompt (Ready to Use)

```
I have a React Vite SPA with Axios for API calls, and a Spring Boot BFF service.
The backend already has OpenTelemetry tracing enabled.

I need to add OpenTelemetry instrumentation to the React frontend and propagate trace IDs 
through the BFF to domain services for end-to-end distributed tracing in Azure Monitor.

Requirements:
- Add OpenTelemetry SDK and instrumentation for React
- Create trace propagation in fetch/HTTP calls to BFF
- Update BFF controller to accept and forward X-Trace-ID header
- Ensure trace IDs appear in logs across all services
- Include local testing example with browser DevTools verification

Generate production-ready code with all dependencies, React setup, BFF configuration, and testing steps.
```

**Expected Output**: package.json updates, otel-setup.ts, API client code, BFF controller with trace forwarding, testing guide

---

## References

- [ADR-0003: Observability Strategy](../../docs/sdd/09-adr/ADR-0003-observability-strategy.md)
- [Phase 3: Backend OpenTelemetry](../phase-3-containerization/enable-opentelemetry-azure-monitor.md)
- [Phase 4: Metrics & Autoscaling](../phase-4-iac-and-cicd/opentelemetry-metrics-and-autoscaling.md)
- [OpenTelemetry Web Instrumentation](https://opentelemetry.io/docs/instrumentation/js/getting-started/browser/)
- [W3C Trace Context](https://www.w3.org/TR/trace-context/)
- [Azure Monitor Application Insights](https://learn.microsoft.com/en-us/azure/azure-monitor/app/app-insights-overview)
