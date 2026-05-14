locals {
  normalized_prefix = lower(replace("${var.project_name}-${var.environment}", "_", "-"))

  generated_resource_group_name            = "${local.normalized_prefix}-rg"
  generated_container_app_environment_name = "${local.normalized_prefix}-cae"
  generated_container_app_name             = "${local.normalized_prefix}-backend"
  generated_static_web_app_name            = "${local.normalized_prefix}-frontend"
  generated_acr_name                       = substr(replace("${local.normalized_prefix}acr", "-", ""), 0, 50)
  generated_apim_name                      = replace("${local.normalized_prefix}-apim", "-", "")

  resolved_resource_group_name            = var.resource_group_name != "" ? var.resource_group_name : local.generated_resource_group_name
  resolved_container_app_environment_name = var.container_app_environment_name != "" ? var.container_app_environment_name : local.generated_container_app_environment_name
  resolved_container_app_name             = var.container_app_name != "" ? var.container_app_name : local.generated_container_app_name
  resolved_static_web_app_name            = var.static_web_app_name != "" ? var.static_web_app_name : local.generated_static_web_app_name
  resolved_acr_name                       = var.acr_name != "" ? lower(var.acr_name) : lower(local.generated_acr_name)
  resolved_apim_name                      = var.apim_name != "" ? var.apim_name : local.generated_apim_name
  resolved_backend_image                  = var.backend_image != "" ? var.backend_image : "${module.acr.login_server}/sistemajava-backend:latest"

  api_entities = toset([
    "clientes",
    "fornecedores",
    "funcionarios",
    "produtos"
  ])
}

module "resource_group" {
  source = "./modules/resource_group"

  name     = local.resolved_resource_group_name
  location = var.location
  tags     = var.tags
}

module "acr" {
  source = "./modules/acr"

  resource_group_name = module.resource_group.name
  location            = module.resource_group.location
  acr_name            = local.resolved_acr_name
  tags                = var.tags
}

module "container_app" {
  source = "./modules/container_app"

  resource_group_name            = module.resource_group.name
  location                       = module.resource_group.location
  container_app_environment_name = local.resolved_container_app_environment_name
  container_app_name             = local.resolved_container_app_name
  backend_image                  = local.resolved_backend_image
  backend_target_port            = var.backend_target_port
  min_replicas                   = var.container_app_min_replicas
  max_replicas                   = var.container_app_max_replicas
  http_concurrency_threshold     = var.http_concurrency_threshold
  registry_server                = module.acr.login_server
  registry_username              = module.acr.admin_username
  registry_password              = module.acr.admin_password
  db_url                         = var.db_url
  db_username                    = var.db_username
  db_password                    = var.db_password
  tags                           = var.tags
}

module "apim" {
  source = "./modules/apim"

  resource_group_name = module.resource_group.name
  location            = module.resource_group.location
  apim_name           = local.resolved_apim_name
  apim_sku_name       = var.apim_sku_name
  publisher_name      = var.apim_publisher_name
  publisher_email     = var.apim_publisher_email
  backend_base_url    = "https://${module.container_app.fqdn}"
  api_entities        = local.api_entities
  tags                = var.tags
}

module "static_web_app" {
  source = "./modules/static_web_app"

  resource_group_name = module.resource_group.name
  location            = module.resource_group.location
  static_web_app_name = local.resolved_static_web_app_name
  sku_tier            = var.static_web_app_sku_tier
  sku_size            = var.static_web_app_sku_size
  tags                = var.tags
}
