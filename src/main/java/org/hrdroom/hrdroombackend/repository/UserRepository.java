package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.*;
import org.hrdroom.hrdroombackend.model.entity.User;
import org.hrdroom.hrdroombackend.model.request.UserProfileUpdateRequest;

import java.util.List;
import java.util.UUID;

@Mapper
public interface UserRepository {

    @Results({
            @Result(property = "userId", column = "user_id"),
            @Result(property = "birthdate", column = "dob"),
            @Result(property = "academicYearId", column = "academic_year_id"),
            @Result(property = "roleId", column = "role_id"),
            @Result(property = "classroomId", column = "classroom_id"),
            @Result(property = "keycloakUserId", column = "keycloak_user_id")
    })
    @Select("""
    SELECT * FROM users u JOIN roles r ON u.role_id = r.role_id
    WHERE u.user_id = #{userId}
    """)
    User findUserById(UUID userId);

    @Results({
            @Result(property = "userId", column = "user_id"),
            @Result(property = "keycloakUserId", column = "keycloak_user_id"),
            @Result(property = "firstName", column = "first_name"),
            @Result(property = "lastName", column = "last_name"),
            @Result(property = "email", column = "email"),
            @Result(property = "gender", column = "gender"),
            @Result(property = "birthdate", column = "dob"),
            @Result(property = "profileImage", column = "profile_image"),
            @Result(property = "classroomId", column = "classroom_id")
    })
    @Select("""
    SELECT u.user_id, u.keycloak_user_id, u.username, u.first_name, u.last_name,
           u.email, u.gender, u.dob, u.profile_image, u.classroom_id
    FROM users u
    JOIN roles r ON r.role_id = u.role_id
    WHERE u.classroom_id = #{classroomId}
      AND u.is_deleted = false
      AND lower(r.role_name) = 'student'
    ORDER BY u.first_name, u.last_name, u.user_id
    """)
    List<User> findStudentsByClassroomId(UUID classroomId);

    @Update("""
    UPDATE users SET
           first_name = #{req.firstName},
           last_name = #{req.lastName},
           profile_image = #{req.profileImageUrl},
           dob = #{req.birthdate},
           address = #{req.address},
           gender = UPPER(#{req.gender})::gender_enum,
           updated_at = CURRENT_TIMESTAMP
    WHERE keycloak_user_id = #{userId}
    """)
    void updateUserById(@Param("userId") UUID userId, @Param("req") UserProfileUpdateRequest request);


    @Update("""
    UPDATE users SET profile_image = #{url} WHERE keycloak_user_id = #{userId}
    """)
    void updateUserProfileImage(@Param("userId") UUID userId, @Param("url") String url);

    @Results({
            @Result(property = "userId", column = "user_id"),
            @Result(property = "birthdate", column = "dob"),
            @Result(property = "academicYearId", column = "academic_year_id"),
            @Result(property = "keycloakUserId", column = "keycloak_user_id")
    })
    @Select("SELECT * FROM users WHERE keycloak_user_id = #{keycloakUserId}")
    User findByKeycloakUserId(UUID keycloakUserId);

    @Results({
            @Result(property = "userId", column = "user_id"),
            @Result(property = "birthdate", column = "dob"),
            @Result(property = "academicYearId", column = "academic_year_id"),
            @Result(property = "keycloakUserId", column = "keycloak_user_id")
    })
    @Select("SELECT * FROM users WHERE email = #{email}")
    User findByEmail(String email);

    @Insert("""
    INSERT INTO users (keycloak_user_id, username, first_name, last_name, email, gender, dob, address, profile_image, is_verified, role_id, time_zone, last_login_at, academic_year_id, classroom_id)
    VALUES (#{keycloakUserId}, #{username}, #{firstName}, #{lastName}, #{email}, UPPER(#{gender})::gender_enum, #{birthdate}, #{address}, #{profileImage}, #{isVerified}, #{roleId}, #{timeZone}, CURRENT_TIMESTAMP, #{academicYearId}, #{classroomId})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    void insertUser(User user);

    @Update("""
    UPDATE users SET
        keycloak_user_id = #{keycloakUserId},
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
        updated_at = CURRENT_TIMESTAMP,
        classroom_id = #{classroomId}
    WHERE email = #{email}
    """)
    void updateUserByEmail(User user);
}
