variable "resource_group_name" {
  description = "Nome do Resource Group."
  type        = string
}

variable "location" {
  description = "Regiao do APIM."
  type        = string
}

variable "apim_name" {
  description = "Nome do APIM (globalmente unico)."
  type        = string
}

variable "apim_sku_name" {
  description = "SKU do APIM no formato <tier>_<capacity>."
  type        = string
}

variable "publisher_name" {
  description = "Publisher name do APIM."
  type        = string
}

variable "publisher_email" {
  description = "Publisher email do APIM."
  type        = string
}

variable "backend_base_url" {
  description = "URL base do backend para roteamento no APIM."
  type        = string
}

variable "api_entities" {
  description = "Entidades com endpoint GET /api/<entidade>."
  type        = set(string)
}

variable "tags" {
  description = "Tags aplicadas ao APIM e recursos correlatos."
  type        = map(string)
  default     = {}
}
