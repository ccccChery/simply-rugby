package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("select roles_id from users_roles where users_id=#{userId} limit 1")
    Long getSystemRoleIdByUserId(@Param("userId") Long userId);

    @Select("select r.view_name from roles r join users_roles ur on r.id=ur.roles_id where ur.users_id=#{userId} limit 1")
    String getSystemRoleNameByUserId(@Param("userId") Long userId);

    @Delete("delete from users_roles where users_id=#{userId}")
    int deleteUserRoles(@Param("userId") Long userId);

    @Insert("insert into users_roles(users_id, roles_id) values(#{userId}, #{roleId})")
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);
}
