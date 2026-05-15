package org.hrdroom.hrdroombackend.utils;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserAuthenticated {

    private final UserRepository userRepository;
    private final UserResponseJwtConverter userResponseJwtConverter;

    public User getCurrentUser(){
        return userRepository.findUserById(UUID.fromString(userResponseJwtConverter.extractUserId(getUserToken())));
    }

    public String getUserToken(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Jwt jwt = (Jwt) authentication.getPrincipal();
        return jwt.getTokenValue();
    }
}
