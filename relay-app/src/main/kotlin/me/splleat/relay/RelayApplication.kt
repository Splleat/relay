package me.splleat.relay

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@ConfigurationPropertiesScan
@SpringBootApplication
class RelayApplication

fun main(args: Array<String>) {
    runApplication<RelayApplication>(*args)
}
