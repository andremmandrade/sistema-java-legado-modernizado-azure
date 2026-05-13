# Frontend and BFF Guidelines

## Frontend architecture
- SPA with clear module boundaries aligned to backend domains.
- Presentation, state, and data-access responsibilities separated.
- Design system and reusable components for consistency.

## Backend for frontend (BFF)
- BFF is recommended when frontend needs aggregation/composition across services.
- BFF should avoid domain business logic and focus on orchestration.
- BFF contracts are public-facing and versioned independently.

## UX, accessibility, and performance
- Critical journeys must be mapped before implementation.
- Accessibility baseline WCAG 2.1 AA for critical pages.
- Performance budgets defined for initial load and interaction.

## Testing expectations
- Component tests for UI modules.
- Integration tests for frontend <-> BFF contracts.
- End-to-end tests for critical user journeys.

## Azure deployment
- Frontend hosted on Azure Static Web Apps.
- BFF hosted on Azure Container Apps.
- Unified observability with correlation id propagated end-to-end.
