package org.hrdroom.hrdroombackend.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.UUID;

@Mapper
public interface RoleRepository {

    @Select("SELECT role_name FROM roles WHERE role_id = #{roleId}")
    String findRoleById(UUID roleId);
}
