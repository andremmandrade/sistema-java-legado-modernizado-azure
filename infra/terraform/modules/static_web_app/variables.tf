variable "resource_group_name" {
  description = "Nome do Resource Group."
  type        = string
}

variable "location" {
  description = "Regiao Azure do recurso."
  type        = string
}

variable "static_web_app_name" {
  description = "Nome da Azure Static Web App."
  type        = string
}

variable "sku_tier" {
  description = "SKU tier da Static Web App."
  type        = string
}

variable "sku_size" {
  description = "SKU size da Static Web App."
  type        = string
}

variable "tags" {
  description = "Tags comuns dos recursos."
  type        = map(string)
  default     = {}
}