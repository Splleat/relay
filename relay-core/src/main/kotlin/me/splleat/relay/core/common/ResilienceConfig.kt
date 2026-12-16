package me.splleat.relay.core.common

import org.springframework.context.annotation.Configuration
import org.springframework.resilience.annotation.EnableResilientMethods

@Configuration(proxyBeanMethods = false)
@EnableResilientMethods
class ResilienceConfig
