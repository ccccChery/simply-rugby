package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.PlayerSkillAssessment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PlayerSkillAssessmentMapper extends BaseMapper<PlayerSkillAssessment> {
    // 继承 BaseMapper，直接拥有对评估表的增删改查能力
}