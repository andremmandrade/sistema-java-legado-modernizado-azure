output "name" {
  description = "Nome da Static Web App."
  value       = azurerm_static_web_app.this.name
}

output "default_host_name" {
  description = "Hostname padrao da Static Web App."
  value       = azurerm_static_web_app.this.default_host_name
}

output "url" {
  description = "URL publica da Static Web App."
  value       = "https://${azurerm_static_web_app.this.default_host_name}"
}

output "api_key" {
  description = "Deployment token da Static Web App."
  value       = azurerm_static_web_app.this.api_key
  sensitive   = true
}