variable "resource_group_name" {
  description = "Nome do Resource Group."
  type        = string
}

variable "location" {
  description = "Regiao Azure dos recursos."
  type        = string
}

variable "container_app_environment_name" {
  description = "Nome do Container Apps Environment."
  type        = string
}

variable "container_app_name" {
  description = "Nome da Container App backend."
  type        = string
}

variable "backend_image" {
  description = "Imagem de container do backend."
  type        = string
}

variable "backend_target_port" {
  description = "Porta interna exposta pelo backend."
  type        = number
}

variable "min_replicas" {
  description = "Quantidade minima de replicas do Container App."
  type        = number
}

variable "max_replicas" {
  description = "Quantidade maxima de replicas do Container App."
  type        = number
}

variable "http_concurrency_threshold" {
  description = "Threshold de requests HTTP concorrentes por replica para escala."
  type        = number
}

variable "registry_server" {
  description = "FQDN do ACR usado para pull da imagem."
  type        = string
}

variable "registry_username" {
  description = "Usuario admin do ACR."
  type        = string
}

variable "registry_password" {
  description = "Senha admin do ACR."
  type        = string
  sensitive   = true
}

variable "db_url" {
  description = "JDBC URL do PostgreSQL para a aplicacao."
  type        = string
}

variable "db_username" {
  description = "Usuario de conexao ao PostgreSQL para a aplicacao."
  type        = string
}

variable "db_password" {
  description = "Senha de conexao ao PostgreSQL para a aplicacao."
  type        = string
  sensitive   = true
}

variable "tags" {
  description = "Tags comuns dos recursos."
  type        = map(string)
  default     = {}
}
