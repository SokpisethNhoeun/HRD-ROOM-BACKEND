package org.hrdroom.hrdroombackend.utils;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.service.AcademicYearService;
import org.hrdroom.hrdroombackend.service.impl.KnockAppService;
import org.springframework.context.annotation.Lazy;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.exception.UnAuthorizedAccessException;
import org.hrdroom.hrdroombackend.mapper.AcademicYearMapper;
import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.AcademicYear;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.RoleRepository;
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
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final AcademicYearMapper academicYearMapper;

    public UserResponse getCurrentUser(){

        String token = getUserToken();

        if (token == null) {
            throw new UnAuthorizedAccessException("Authentication token not found");
        }

        UUID userId = userResponseJwtConverter.extractUserId(token);

        User user = userRepository.findByKeycloakUserId(userId);
        UserResponse userResponse = userMapper.toUserResponse(user);

        if (userResponse == null) {
            throw new ResourceNotFoundException("User not found");
        }

        if(userResponse.getActiveAcademicYearId() == null || userResponse.getActiveAcademicYearId().getName() == null
                || userResponse.getActiveAcademicYearId().getGeneration() == null){
            try {
                AcademicYear academicYear = userResponseJwtConverter.extractAcademicYear(token);
                if (academicYear != null) {

                    if(academicYear.getName() == null) academicYear.setName("14-Gen");
                    if(academicYear.getGeneration() == null) academicYear.setGeneration(14L);

                    userResponse.setActiveAcademicYearId(academicYearMapper.ToActiveAcademicYearResponse(academicYear));
                }
            } catch (Exception e) {}
        }

        if(user.getRoleId() != null) {
            userResponse.setRole(roleRepository.findRoleNameById(user.getRoleId()));
        }

        return userResponse;
    }

    public String getUserToken(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt.getTokenValue();
        }
        return null;
    }

    public UUID getKeycloakUserId() {
        String token = getUserToken();
        if (token == null) {
            throw new UnAuthorizedAccessException("Authentication token not found");
        }
        return userResponseJwtConverter.extractUserId(token);
    }
}
