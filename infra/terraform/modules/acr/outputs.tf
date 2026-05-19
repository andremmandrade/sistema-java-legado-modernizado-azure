output "name" {
  description = "Nome do ACR."
  value       = azurerm_container_registry.this.name
}

output "login_server" {
  description = "Login server do ACR."
  value       = azurerm_container_registry.this.login_server
}

output "admin_username" {
  description = "Usuario admin do ACR."
  value       = azurerm_container_registry.this.admin_username
}

output "admin_password" {
  description = "Senha admin do ACR."
  value       = azurerm_container_registry.this.admin_password
  sensitive   = true
}
