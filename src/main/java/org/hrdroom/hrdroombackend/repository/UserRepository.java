package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.request.UserProfileUpdateRequest;
import org.hrdroom.hrdroombackend.model.response.UserResponse;

import java.util.UUID;

@Mapper
public interface UserRepository {

    @Select("""
    SELECT * FROM users u JOIN roles r ON u.role_id = r.role_id
    WHERE u.keycloak_user_id = #{userId}
    """)
    @Result(property = "birthdate", column = "dob")
    @Result(property = "academicYearId", column = "academic_year_id")
    @Result(property = "roleId", column = "role_id")
    User findUserById(UUID userId);

    @Select("""
    SELECT * FROM users u JOIN roles r ON u.role_id = r.role_id
    WHERE u.user_id = #{userId}
    """)
    @Result(property = "birthdate", column = "dob")
    @Result(property = "academicYearId", column = "academic_year_id")
    User findUserByInternalId(UUID userId);

    @Update("""
    UPDATE users SET
           first_name = #{req.firstName},
           last_name = #{req.lastName},
           profile_image = #{req.profileImage},
           dob = #{req.birthdate},
           address = #{req.address},
           gender = #{req.gender}::gender_enum,
           updated_at = CURRENT_TIMESTAMP
    WHERE keycloak_user_id = #{userId}
    """)
    void updateUserById(@Param("userId") UUID userId, @Param("req") UserProfileUpdateRequest request);


    @Update("""
    UPDATE users SET profile_image = #{url} WHERE user_id = #{userId}
    """)
    void updateUserProfileImage(@Param("userId") UUID userId, @Param("url") String url);

    @Result(property = "birthdate", column = "dob")
    @Result(property = "academicYearId", column = "academic_year_id")
    @Select("SELECT * FROM users WHERE keycloak_user_id = #{keycloakUserId}")
    User findByKeycloakUserId(UUID keycloakUserId);

    @Insert("""
    INSERT INTO users (keycloak_user_id, username, first_name, last_name, email, gender, dob, address, profile_image, is_verified, role_id, time_zone, last_login_at, academic_year_id)
    VALUES (#{keycloakUserId}, #{username}, #{firstName}, #{lastName}, #{email}, #{gender}::gender_enum, #{birthdate}, #{address}, #{profileImage}, #{isVerified}, #{roleId}, #{timeZone}, CURRENT_TIMESTAMP, #{academicYearId})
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
        dob = #{birthdate},
        address = #{address},
        profile_image = #{profileImage},
        is_verified = #{isVerified},
        role_id = #{roleId},
        time_zone = #{timeZone},
        academic_year_id = #{academicYearId},
        updated_at = CURRENT_TIMESTAMP
    WHERE keycloak_user_id = #{keycloakUserId}
    """)
    void updateUserByKeycloakUserId(User user);
}
