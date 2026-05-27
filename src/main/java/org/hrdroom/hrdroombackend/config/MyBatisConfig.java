package org.hrdroom.hrdroombackend.config;

import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandlerRegistry;
import org.hrdroom.hrdroombackend.utils.typeHandler.EnumTypeHandler;
import org.hrdroom.hrdroombackend.utils.typeHandler.UuidTypeHandler;
import org.mybatis.spring.boot.autoconfigure.ConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
public class MyBatisConfig {

    @Bean
    public ConfigurationCustomizer configurationCustomizer(){
        return configuration -> {
            TypeHandlerRegistry registry = configuration.getTypeHandlerRegistry();
            registry.register(UUID.class, JdbcType.OTHER, new UuidTypeHandler());
            configuration.setDefaultEnumTypeHandler(EnumTypeHandler.class);
            configuration.setMapUnderscoreToCamelCase(true);
        };
    }
}
