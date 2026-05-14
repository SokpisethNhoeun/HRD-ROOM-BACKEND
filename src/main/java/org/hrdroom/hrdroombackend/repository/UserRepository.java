package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.request.UserProfileUpdateRequest;

import java.util.UUID;

@Mapper
public interface UserRepository {

    @Select("""
    SELECT u.user_id, u.keycloak_user_id, u.username, u.first_name, u.last_name, u.email,
           u.gender, u.dob, u.address, u.profile_image, u.is_verified,
           u.last_login_at, u.time_zone, u.created_at, u.updated_at, u.role_id,
           r.role_name as role
    FROM users u
    JOIN roles r ON u.role_id = r.role_id
    WHERE u.keycloak_user_id = #{userId}
    """)
    User findUserById(UUID userId);

    @Update("""
    UPDATE users SET
           first_name = #{req.firstName},
           last_name = #{req.lastName},
           profile_image = #{req.profileImage},
           dob = #{req.dob},
           address = #{req.address},
           gender = #{req.gender}::gender_enum,
           updated_at = CURRENT_TIMESTAMP
    WHERE keycloak_user_id = #{userId}
    """)
    void updateUserById(@Param("userId") UUID userId, @Param("req") UserProfileUpdateRequest request);

    @Select("SELECT role_id FROM roles WHERE UPPER(TRIM(role_name)) = UPPER(TRIM(#{roleName}))")
    UUID findRoleIdByName(String roleName);

    @Select("SELECT * FROM users WHERE keycloak_user_id = #{keycloakUserId}")
    User findByKeycloakUserId(UUID keycloakUserId);

    @Insert("""
    INSERT INTO users (keycloak_user_id, username, first_name, last_name, email, gender, dob, address, profile_image, is_verified, role_id, time_zone, last_login_at)
    VALUES (#{keycloakUserId}, #{username}, #{firstName}, #{lastName}, #{email}, #{gender}::gender_enum, #{dob}, #{address}, #{profileImage}, #{isVerified}, #{roleId}, #{timeZone}, CURRENT_TIMESTAMP)
    """)
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    void insertUser(User user);

    @Update("""
    UPDATE users SET
        username = #{username},
        first_name = #{firstName},
        last_name = #{lastName},
        email = #{email},
        gender = #{gender}::gender_enum,
        dob = #{dob},
        address = #{address},
        profile_image = #{profileImage},
        is_verified = #{isVerified},
        role_id = #{roleId},
        time_zone = #{timeZone},
        updated_at = CURRENT_TIMESTAMP
    WHERE keycloak_user_id = #{keycloakUserId}
    """)
    void updateUserByKeycloakUserId(User user);

}