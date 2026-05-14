variable "resource_group_name" {
  description = "Nome do Resource Group."
  type        = string
}

variable "location" {
  description = "Regiao Azure para o ACR."
  type        = string
}

variable "acr_name" {
  description = "Nome do Azure Container Registry (globalmente unico)."
  type        = string
}

variable "tags" {
  description = "Tags aplicadas ao ACR."
  type        = map(string)
  default     = {}
}
