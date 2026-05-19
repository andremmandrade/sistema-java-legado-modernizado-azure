resource "azurerm_api_management" "this" {
  name                = var.apim_name
  location            = var.location
  resource_group_name = var.resource_group_name
  publisher_name      = var.publisher_name
  publisher_email     = var.publisher_email
  sku_name            = var.apim_sku_name
  tags                = var.tags
}

resource "azurerm_api_management_product" "backend" {
  product_id            = "backend-product"
  api_management_name   = azurerm_api_management.this.name
  resource_group_name   = var.resource_group_name
  display_name          = "Backend APIs"
  description           = "Colecao de APIs do backend Sistema Java"
  subscription_required = false
  approval_required     = false
  published             = true
}

resource "azurerm_api_management_api" "entity" {
  for_each = var.api_entities

  name                = "${each.key}-api"
  resource_group_name = var.resource_group_name
  api_management_name = azurerm_api_management.this.name
  revision            = "1"
  display_name        = title(each.key)
  path                = each.key
  protocols           = ["https"]
  service_url         = "${var.backend_base_url}/api/${each.key}"
}

resource "azurerm_api_management_api_operation" "get_collection" {
  for_each = var.api_entities

  operation_id        = "get-${each.key}"
  api_name            = azurerm_api_management_api.entity[each.key].name
  api_management_name = azurerm_api_management.this.name
  resource_group_name = var.resource_group_name
  display_name        = "Get ${title(each.key)}"
  method              = "GET"
  url_template        = "/"

  response {
    status_code = 200
    description = "Successful response"
  }
}

resource "azurerm_api_management_product_api" "entity_link" {
  for_each = var.api_entities

  api_name            = azurerm_api_management_api.entity[each.key].name
  product_id          = azurerm_api_management_product.backend.product_id
  api_management_name = azurerm_api_management.this.name
  resource_group_name = var.resource_group_name
}
