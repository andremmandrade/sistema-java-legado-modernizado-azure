# Security Baseline

## Identity and access
- Use managed identity where possible.
- Enforce least privilege RBAC.
- Separate roles for runtime, deployment, and operations.

## Secrets and config
- Store secrets in Azure Key Vault.
- Use environment-specific configuration.
- Never commit secrets or credentials.

## Application security
- Input validation and canonicalization.
- Parameterized queries only.
- Standardized error handling without sensitive leakage.

## Supply chain
- Dependency scanning in CI.
- SAST and secret scanning enabled.
- Base image patch policy documented.
