output "resource_group_name" {
  description = "Nome do Resource Group criado."
  value       = module.resource_group.name
}

output "acr_name" {
  description = "Nome do Azure Container Registry criado."
  value       = module.acr.name
}

output "acr_login_server" {
  description = "Login server do Azure Container Registry."
  value       = module.acr.login_server
}

output "backend_image_name" {
  description = "Imagem de backend esperada para deploy no ACA."
  value       = local.resolved_backend_image
}

output "container_app_fqdn" {
  description = "FQDN da Container App backend."
  value       = module.container_app.fqdn
}

output "backend_base_url" {
  description = "URL base do backend (Container App)."
  value       = "https://${module.container_app.fqdn}"
}

output "apim_name" {
  description = "Nome do APIM criado."
  value       = module.apim.name
}

output "apim_gateway_url" {
  description = "Gateway URL do APIM."
  value       = module.apim.gateway_url
}

output "apim_developer_portal_url" {
  description = "URL do Developer Portal do APIM."
  value       = module.apim.developer_portal_url
}
