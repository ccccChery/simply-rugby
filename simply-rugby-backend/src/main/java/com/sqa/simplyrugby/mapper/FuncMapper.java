package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.Banner;
import com.sqa.simplyrugby.entity.Func;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FuncMapper extends BaseMapper<Func> {
    @Select("select * from funcs where id in(select funcs_id from roles_funcs where roles_id in(select roles_id from users_roles where users_id=#{userId}))")
    List<Func> getFuncListByUserId(@Param("userId") Long userId);
}
