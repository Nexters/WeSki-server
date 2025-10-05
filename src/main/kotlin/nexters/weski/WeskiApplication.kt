package nexters.weski

import nexters.weski.auth.JwtProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication(scanBasePackages = ["nexters.weski"])
@EnableScheduling
@EnableConfigurationProperties(JwtProperties::class)
class WeskiApplication

fun main(args: Array<String>) {
    runApplication<WeskiApplication>(*args)
}
