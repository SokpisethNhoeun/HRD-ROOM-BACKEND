package org.hrdroom.hrdroombackend.utils;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserAuthenticated {

    private final UserResponseJwtConverter userResponseJwtConverter;
    public User getCurrentUser(){
       Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
       return userResponseJwtConverter.getUser((Jwt) authentication.getPrincipal());
    }
}
