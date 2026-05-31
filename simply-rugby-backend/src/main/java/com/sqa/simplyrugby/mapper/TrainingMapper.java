package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.Training;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TrainingMapper extends BaseMapper<Training> {

    @Select("SELECT COUNT(*) FROM trainings WHERE team_id = #{teamId}")
    Integer countByTeamId(Long teamId);
}
