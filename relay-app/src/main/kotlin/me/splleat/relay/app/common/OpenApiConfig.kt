package me.splleat.relay.app.common

import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityRequirement
import io.swagger.v3.oas.models.security.SecurityScheme
import io.swagger.v3.oas.models.servers.Server
import org.springdoc.core.utils.SpringDocUtils
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class OpenApiConfig {

    init {
        SpringDocUtils.getConfig().replaceWithClass(Long::class.javaObjectType, String::class.java)
        SpringDocUtils.getConfig().replaceWithClass(Long::class.javaPrimitiveType, String::class.java)
    }

    @Bean
    fun openApi(): OpenAPI = OpenAPI()
        .info(Info().title("Relay API").version("v1"))
        .servers(listOf(Server().url("/")))
        .components(Components().addSecuritySchemes("csrf", SecurityScheme().type(SecurityScheme.Type.APIKEY)
            .`in`(SecurityScheme.In.HEADER).name("X-CSRF-TOKEN")))
        .addSecurityItem(SecurityRequirement().addList("csrf"))
}
