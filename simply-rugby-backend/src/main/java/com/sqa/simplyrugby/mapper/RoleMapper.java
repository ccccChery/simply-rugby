package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.Func;
import com.sqa.simplyrugby.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    @Select("select count(*) from users_roles where roles_id=1 and users_id=#{userId}")
    Integer isAdmin(@Param("userId") Long userId);

    @Select("select id from roles where lower(view_name)=lower(#{viewName}) limit 1")
    Long getRoleIdByViewName(@Param("viewName") String viewName);
}
