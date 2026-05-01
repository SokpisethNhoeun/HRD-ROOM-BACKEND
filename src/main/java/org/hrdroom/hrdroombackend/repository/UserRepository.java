package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.hrdroom.hrdroombackend.model.entity.User;

import java.util.List;

@Mapper
public interface UserRepository {

    @Select("""
        SELECT first_name, last_name, email,
               gender, address, profile_image,
               is_verified, role, dob, keycloak_user_id,
               created_at, updated_at
        FROM users;
    """)
    List<User> findAll();

    @Select("""
        SELECT first_name, last_name, email,
               gender, address, profile_image,
               is_verified, role, dob, keycloak_user_id,
               created_at, updated_at
        FROM users WHERE email = #{email};
    """)
    User findByEmail(String email);


}
