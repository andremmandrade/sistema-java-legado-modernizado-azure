output "name" {
  description = "Nome do Resource Group."
  value       = azurerm_resource_group.this.name
}

output "location" {
  description = "Regiao do Resource Group."
  value       = azurerm_resource_group.this.location
}
