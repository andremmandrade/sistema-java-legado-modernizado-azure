variable "project_name" {
  description = "Prefixo do projeto usado nos nomes dos recursos."
  type        = string
  default     = "sistemajava"
}

variable "environment" {
  description = "Ambiente alvo (ex: dev, hml, prod)."
  type        = string
  default     = "dev"
}

variable "location" {
  description = "Regiao Azure para os recursos."
  type        = string
  default     = "brazilsouth"
}

variable "resource_group_name" {
  description = "Nome opcional do Resource Group. Se vazio, o nome sera gerado automaticamente."
  type        = string
  default     = ""
}

variable "container_app_environment_name" {
  description = "Nome opcional do Container Apps Environment."
  type        = string
  default     = ""
}

variable "container_app_name" {
  description = "Nome opcional da Container App do backend."
  type        = string
  default     = ""
}

variable "acr_name" {
  description = "Nome opcional do Azure Container Registry. Deve ser globalmente unico e alfanumerico."
  type        = string
  default     = ""
}

variable "apim_name" {
  description = "Nome opcional do API Management. Deve ser globalmente unico."
  type        = string
  default     = ""
}

variable "static_web_app_name" {
  description = "Nome opcional da Azure Static Web App do frontend."
  type        = string
  default     = ""
}

variable "static_web_app_location" {
  description = "Regiao suportada para Azure Static Web Apps."
  type        = string
  default     = "eastus2"
}

variable "backend_image" {
  description = "Imagem de container do backend publicada em registry acessivel."
  type        = string
  default     = ""
}

variable "db_url" {
  description = "JDBC URL do PostgreSQL para o backend (ex: jdbc:postgresql://host:5432/db?sslmode=require)."
  type        = string
}

variable "db_username" {
  description = "Usuario de conexao do PostgreSQL para o backend."
  type        = string
}

variable "db_password" {
  description = "Senha de conexao do PostgreSQL para o backend."
  type        = string
  sensitive   = true
}

variable "backend_target_port" {
  description = "Porta interna do container backend."
  type        = number
  default     = 8080
}

variable "container_app_min_replicas" {
  description = "Quantidade minima de replicas do backend no Container Apps."
  type        = number
  default     = 1
}

variable "container_app_max_replicas" {
  description = "Quantidade maxima de replicas do backend no Container Apps."
  type        = number
  default     = 10
}

variable "http_concurrency_threshold" {
  description = "Threshold de requests HTTP concorrentes por replica para escala KEDA."
  type        = number
  default     = 50
}

variable "apim_publisher_name" {
  description = "Nome do publisher no APIM."
  type        = string
  default     = "Elevate BSB"
}

variable "apim_publisher_email" {
  description = "Email do publisher no APIM."
  type        = string
  default     = "admin@contoso.com"
}

variable "apim_sku_name" {
  description = "SKU do APIM no formato <tier>_<capacity>, ex: Developer_1."
  type        = string
  default     = "Developer_1"
}

variable "static_web_app_sku_tier" {
  description = "SKU tier da Static Web App (Free ou Standard)."
  type        = string
  default     = "Free"
}

variable "static_web_app_sku_size" {
  description = "SKU size da Static Web App (Free ou Standard)."
  type        = string
  default     = "Free"
}

variable "tags" {
  description = "Tags comuns aplicadas a todos os recursos."
  type        = map(string)
  default = {
    managed_by = "terraform"
    project    = "sistemajava"
  }
}
