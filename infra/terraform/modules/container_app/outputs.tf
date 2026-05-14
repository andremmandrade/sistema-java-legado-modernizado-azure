output "name" {
  description = "Nome da Container App backend."
  value       = azurerm_container_app.this.name
}

output "fqdn" {
  description = "FQDN da ultima revisao da Container App."
  value       = azurerm_container_app.this.latest_revision_fqdn
}

output "url" {
  description = "URL publica da Container App."
  value       = "https://${azurerm_container_app.this.latest_revision_fqdn}"
}
