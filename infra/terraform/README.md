# Terraform - Plataforma Azure (RG + Container Apps + APIM)

Esta estrutura cria:

- Resource Group
- Azure Container Registry (ACR)
- Azure Container Apps Environment + Container App para o backend
- Azure API Management (Developer SKU)
- Azure Static Web App para o frontend React
- APIs registradas no APIM para:
  - `/api/clientes`
  - `/api/fornecedores`
  - `/api/funcionarios`
  - `/api/produtos`
- Product publicado no APIM para exposicao no Developer Portal

## Pre-requisitos

- Terraform >= 1.6
- Azure CLI autenticado (`az login`)

## Como usar

1. Entre na pasta:

```bash
cd infra/terraform
```

2. Copie o arquivo de variaveis:

```bash
cp terraform.tfvars.example terraform.tfvars
```

3. Ajuste `backend_image` para a imagem real do backend.

Tambem preencha as variaveis de banco no `terraform.tfvars`:

- `db_url`
- `db_username`
- `db_password`

Se quiser usar um nome fixo para o frontend, ajuste `static_web_app_name`.
Se o seu tenant/assinatura exigir outra regiao suportada, ajuste `static_web_app_location`.

Se `backend_image` ficar vazio, o Terraform monta automaticamente:

- `<acr_login_server>/sistemajava-backend:latest`

4. Execute:

```bash
terraform init
terraform fmt -recursive
terraform validate
terraform plan -out tfplan
terraform apply -auto-approve tfplan
```

5. Build e push da imagem do backend para o ACR:

```bash
ACR_NAME=$(terraform output -raw acr_name)
az acr build \
  --registry "$ACR_NAME" \
  --image sistemajava-backend:latest \
  --file ../../Dockerfile \
  ../..
```

6. Atualize o ACA para consumir a imagem publicada:

```bash
terraform apply -auto-approve
```

7. Use os outputs da Static Web App para configurar o deploy do frontend:

- `static_web_app_url`
- `static_web_app_default_host_name`
- `static_web_app_deployment_token`

O frontend React deve ser buildado com `VITE_API_BASE_URL` apontando para o gateway do APIM antes do deploy.

## URLs apos o apply

Use os outputs:

- `apim_gateway_url`
- `apim_developer_portal_url`
- `backend_base_url`

## Observacoes

- O nome do APIM precisa ser globalmente unico no Azure.
- O nome do ACR tambem precisa ser globalmente unico e alfanumerico.
- O Developer Portal fica disponivel quando o APIM e criado (Developer SKU).
- As APIs sao publicadas em um product chamado `backend-product` para facilitar teste no portal.
- O ACA esta configurado com autoscale HTTP (KEDA) por concorrencia via `http_concurrency_threshold`.
- A senha do banco e gravada como secret do Container App e referenciada por `SPRING_DATASOURCE_PASSWORD` via `secretRef`.
