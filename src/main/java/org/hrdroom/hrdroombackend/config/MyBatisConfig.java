package org.hrdroom.hrdroombackend.config;

import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandlerRegistry;
import org.hrdroom.hrdroombackend.config.typehandler.EnumTypeHandler;
import org.hrdroom.hrdroombackend.config.typehandler.UuidTypeHandler;
import org.mybatis.spring.boot.autoconfigure.ConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
public class MyBatisConfig {

    @Bean
    public ConfigurationCustomizer mybatisConfigurationCustomizer() {
        return configuration -> {
            TypeHandlerRegistry registry = configuration.getTypeHandlerRegistry();

            // Register UUID globally
            registry.register(UUID.class, JdbcType.OTHER, new UuidTypeHandler());

            // Register enum handler globally
            configuration.setDefaultEnumTypeHandler(EnumTypeHandler.class);
        };
    }
}