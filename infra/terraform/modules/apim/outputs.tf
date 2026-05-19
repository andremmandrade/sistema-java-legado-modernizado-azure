output "name" {
  description = "Nome do API Management."
  value       = azurerm_api_management.this.name
}

output "gateway_url" {
  description = "URL do gateway do APIM."
  value       = "https://${azurerm_api_management.this.name}.azure-api.net"
}

output "developer_portal_url" {
  description = "URL do developer portal do APIM."
  value       = "https://${azurerm_api_management.this.name}.developer.azure-api.net"
}
