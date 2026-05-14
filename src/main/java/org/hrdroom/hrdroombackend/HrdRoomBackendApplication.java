package org.hrdroom.hrdroombackend;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "Bearer",
        bearerFormat = "JWT"
)
@EnableFeignClients
@org.springframework.scheduling.annotation.EnableScheduling
public class HrdRoomBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(HrdRoomBackendApplication.class, args);
    }
}
