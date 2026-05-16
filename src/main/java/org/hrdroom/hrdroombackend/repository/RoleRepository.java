package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.UUID;

@Mapper
public interface RoleRepository {

    @Select("SELECT role_name FROM roles WHERE role_id = #{roleId}")
    String findRoleNameById(UUID roleId);

    @Select("SELECT role_id FROM roles WHERE UPPER(TRIM(role_name)) = UPPER(TRIM(#{roleName}))")
    UUID findRoleIdByName(String roleName);
}
