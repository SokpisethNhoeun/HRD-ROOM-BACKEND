package org.hrdroom.hrdroombackend.config;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Data
public class AdminUserConfig {
    @Value("${admin.username}")
    private String username;

    @Value("${admin.password}")
    private String password;
}
