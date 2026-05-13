package org.hrdroom.hrdroombackend.security;

import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.thymeleaf.extras.springsecurity6.util.SpringSecurityContextUtils;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
@Component
public class JwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {
        Collection<SimpleGrantedAuthority> authorities = ((List<String>) jwt.getClaimAsMap("realm_access").get("roles"))
                .stream().map(SimpleGrantedAuthority::new).collect(Collectors.toSet());

        return new JwtAuthenticationToken(jwt, authorities);
    }
}
