package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.Fixture;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface FixtureMapper extends BaseMapper<Fixture> {

    @Select("SELECT COUNT(*) FROM fixtures WHERE team_id = #{teamId}")
    Integer countByTeamId(Long teamId);
}
