package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.UUID;

@Mapper
public interface RoleRepository {

    @Select("SELECT role_name FROM roles WHERE role_id = #{roleId}")
    String findRoleNameById(UUID roleId);

    @Select("SELECT role_id FROM roles WHERE LOWER(role_name) = LOWER(#{role})")
    UUID findRoleIdByName(String role);

    @Select("INSERT INTO roles(role_name, description) VALUES (#{role}, null) RETURNING role_id")
    UUID insertRole(String role);
}
