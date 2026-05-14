variable "name" {
  description = "Nome do Resource Group."
  type        = string
}

variable "location" {
  description = "Regiao Azure do Resource Group."
  type        = string
}

variable "tags" {
  description = "Tags aplicadas ao Resource Group."
  type        = map(string)
  default     = {}
}
