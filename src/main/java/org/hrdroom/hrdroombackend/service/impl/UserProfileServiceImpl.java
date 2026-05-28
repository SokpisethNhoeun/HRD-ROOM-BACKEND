package org.hrdroom.hrdroombackend.service.impl;

import lombok.RequiredArgsConstructor;
import org.hrdroom.hrdroombackend.mapper.ClassroomMapper;
import org.hrdroom.hrdroombackend.model.entity.Classroom;
import org.hrdroom.hrdroombackend.model.response.SubjectResponse;
import org.hrdroom.hrdroombackend.service.AcademicYearService;
import org.hrdroom.hrdroombackend.config.KeycloakConfig;
import org.hrdroom.hrdroombackend.exception.ForbiddenAccessException;
import org.hrdroom.hrdroombackend.exception.ResourceNotFoundException;
import org.hrdroom.hrdroombackend.mapper.AcademicYearMapper;
import org.hrdroom.hrdroombackend.mapper.UserMapper;
import org.hrdroom.hrdroombackend.model.entity.AcademicYear;
import org.hrdroom.hrdroombackend.model.entity.FileMetaData;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.enumeration.StorageFolder;
import org.hrdroom.hrdroombackend.model.request.UserProfileUpdateRequest;
import org.hrdroom.hrdroombackend.model.response.UserResponse;
import org.hrdroom.hrdroombackend.repository.RoleRepository;
import org.hrdroom.hrdroombackend.repository.UserRepository;
import org.hrdroom.hrdroombackend.service.ClassroomService;
import org.hrdroom.hrdroombackend.service.SubjectService;
import org.hrdroom.hrdroombackend.service.UserProfileService;
import org.hrdroom.hrdroombackend.utils.S3Utils;
import org.hrdroom.hrdroombackend.utils.UserAuthenticated;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserProfileServiceImpl implements UserProfileService {

    private final UserAuthenticated userAuthenticated;
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final Keycloak adminClient;
    private final KeycloakConfig keycloakConfig;
    private final S3Utils s3Utils;
    private final RoleRepository roleRepository;
    private final AcademicYearService academicYearService;
    private final AcademicYearMapper academicYearMapper;
    private final ClassroomService classroomService;
    private final ClassroomMapper classroomMapper;
    private final SubjectService subjectService;

    @Override
    public UserResponse getCurrentUserProfile() {
        return getUserById(userAuthenticated.getCurrentUser().getUserId());
    }

    @Override
    @Cacheable(value = "userProfile", key = "#userId", condition = "#userId != null", unless = "#result == null")
    public UserResponse getUserById(UUID userId) {

        UserResponse currentUser = userAuthenticated.getCurrentUser();
        User targetUser = userRepository.findUserById(userId);

        if (targetUser == null) {
            throw new ResourceNotFoundException("User not found");
        }

        // Access Control Logic
        if (currentUser.getRole().equals("student")) {
            // A student can see their own profile
            boolean isSelf = currentUser.getUserId().equals(userId);
            
            // A student can see any teacher's profile
            String targetRole = roleRepository.findRoleNameById(targetUser.getRoleId());
            boolean isTargetTeacher = "teacher".equalsIgnoreCase(targetRole);
            
            // A student can see other students in the same classroom
            boolean sameClassroom = currentUser.getClassroom() != null && 
                                   currentUser.getClassroom().getClassroomId() != null && 
                                   currentUser.getClassroom().getClassroomId().equals(targetUser.getClassroomId());

            if (!isSelf && !isTargetTeacher && !sameClassroom) {
                throw new ForbiddenAccessException("You do not have permission to view this profile");
            }
        }

        UserResponse userResponse = userMapper.toUserResponse(targetUser);

        if(userResponse.getRole() == null) {
            userResponse.setRole(roleRepository.findRoleNameById(targetUser.getRoleId()));
        }

        if(userResponse.getActiveAcademicYearId().getName() == null || userResponse.getActiveAcademicYearId().getGeneration() == null) {

            AcademicYear academicYear = academicYearService.getActiveAcademicYear();
            userResponse.setActiveAcademicYearId(academicYearMapper.ToActiveAcademicYearResponse(academicYear));
            Classroom classroom = classroomService.getClassroomById(targetUser.getClassroomId());

            if(classroom == null) classroom = new Classroom();

            userResponse.setClassroom(classroomMapper.toClassroomProfileResponse(classroom));
        }

        userResponse.setFullName(targetUser.getFullName());

        if(userResponse.getProfileImageUrl()  == null){
            userResponse.setProfileImageUrl("");
        }

        if("teacher".equalsIgnoreCase(userResponse.getRole())) {
            List<String> subjects = subjectService.getSubjectsByTeacherId(userId)
                    .stream()
                    .map(SubjectResponse::getSubjectName)
                    .toList();
            userResponse.setTaughtSubjects(subjects);

            // get teacher generation;
            userResponse.setGeneration(academicYearService.getAcademicYearId(targetUser.getAcademicYearId()).getGeneration());
            userResponse.setActiveAcademicYearId(null);
            userResponse.setClassroom(null);

            // get taught classroom
            userResponse.setTaughtClassrooms(classroomService.getTaughtClassrooms());
        }

        if(userResponse.getGender() == null){
            userResponse.setGender("");
        }

        if(userResponse.getAddress() == null){
            userResponse.setAddress("");
        }

        return userResponse;
    }

    @Transactional
    @Override
    @Caching(evict = {
            @CacheEvict(value = "userProfile", key = "@userAuthenticated.currentUser.userId"),
            @CacheEvict(value = "userProfile", key = "#keycloakUserId", condition = "#keycloakUserId != null")
    })
    public void updateUserProfile(UserProfileUpdateRequest userRequest) {
        UUID keycloakUserId = userAuthenticated.getKeycloakUserId();

        User existingUser = userRepository.findByKeycloakUserId(keycloakUserId);
        if (existingUser == null) {
            throw new ResourceNotFoundException("User not found in database");
        }

        UserRepresentation kcUser = adminClient.realm(keycloakConfig.getRealm())
                .users()
                .get(keycloakUserId.toString())
                .toRepresentation();

        if (kcUser == null) {
            throw new ResourceNotFoundException("User not found in Keycloak");
        }

        kcUser.setFirstName(userRequest.getFirstName());
        kcUser.setLastName(userRequest.getLastName());

        Map<String, List<String>> attributes = kcUser.getAttributes();
        if (attributes == null) {
            attributes = new HashMap<>();
        }

        String finalProfileImageUrl = (userRequest.getProfileImageUrl() != null && !userRequest.getProfileImageUrl().isBlank())
                ? userRequest.getProfileImageUrl()
                : existingUser.getProfileImage();

        attributes.put("gender", List.of(userRequest.getGender().name().toLowerCase()));
        attributes.put("birthdate", List.of(userRequest.getBirthdate().toString()));
        attributes.put("address", List.of(userRequest.getAddress() != null ? userRequest.getAddress() : ""));
        attributes.put("profileImageUrl", List.of(finalProfileImageUrl != null ? finalProfileImageUrl : ""));
        kcUser.setAttributes(attributes);

        adminClient.realm(keycloakConfig.getRealm()).users().get(keycloakUserId.toString()).update(kcUser);

        UserProfileUpdateRequest userUpdate = UserProfileUpdateRequest.builder()
                .firstName(userRequest.getFirstName())
                .lastName(userRequest.getLastName())
                .gender(userRequest.getGender())
                .address(userRequest.getAddress())
                .profileImageUrl(finalProfileImageUrl)
                .birthdate(userRequest.getBirthdate())
                .build();

        userRepository.updateUserById(keycloakUserId, userUpdate);
    }

    @Transactional
    @Override
    @CacheEvict(value = "userProfile", key = "@userAuthenticated.currentUser.userId")
    public FileMetaData uploadProfileImage(MultipartFile file) {

        FileMetaData fileMetaData = s3Utils.uploadFile(StorageFolder.PROFILES, file);
        UUID keycloakUserId = userAuthenticated.getKeycloakUserId();

        userRepository.updateUserProfileImage(keycloakUserId, fileMetaData.getResourceUrl());

        UserRepresentation kcUser = adminClient.realm(keycloakConfig.getRealm())
                .users()
                .get(keycloakUserId.toString())
                .toRepresentation();

        if (kcUser != null) {
            Map<String, List<String>> attributes = kcUser.getAttributes();
            if (attributes == null) {
                attributes = new HashMap<>();
            }
            attributes.put("profileImageUrl", List.of(fileMetaData.getResourceUrl()));
            kcUser.setAttributes(attributes);
            adminClient.realm(keycloakConfig.getRealm()).users().get(keycloakUserId.toString()).update(kcUser);
        }

        return fileMetaData;
    }
}
