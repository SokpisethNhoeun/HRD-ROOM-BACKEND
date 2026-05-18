package org.hrdroom.hrdroombackend.utils;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.mapper.AcademicYearMapper;
import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.AcademicYear;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.response.ActiveAcademicYearResponse;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.RoleRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.keycloak.admin.client.Keycloak;
import org.hrdroom.hrdroombackend.exception.UnAuthorizedAccessException;
import org.springframework.beans.factory.annotation.Value;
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
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final AcademicYearMapper academicYearMapper;

    public UserResponse getCurrentUser(){
        String token = getUserToken();
        if (token == null) {
            throw new UnAuthorizedAccessException("User is not authenticated");
        }
        UUID userId = userResponseJwtConverter.extractUserId(token);
        UserResponse user = userMapper.toUserResponse(userRepository.findUserById(userId));

        if(user.getActiveAcademicYearId() == null){
            user.setActiveAcademicYearId(academicYearMapper.ToActiveAcademicYearResponse(userResponseJwtConverter.extractAcademicYear(token)));
        }

        if(user.getRole() != null) {
            if(user.getRole().length() > 30){
                user.setRole(roleRepository.findRoleById(UUID.fromString(user.getRole())));
            }
        }

        if(user.getFullName() == null){
            user.setFullName(user.getFirstName()+" "+user.getLastName());
        }

        return user;
    }

    public String getUserToken(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt.getTokenValue();
        }
        return null;
    }
}
