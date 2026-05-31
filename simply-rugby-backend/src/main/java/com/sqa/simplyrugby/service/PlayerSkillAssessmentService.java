package com.sqa.simplyrugby.service;

import com.sqa.simplyrugby.entity.PlayerSkillAssessment;
import com.sqa.simplyrugby.vo.PlayerSkillAssessmentVO;
import com.sqa.simplyrugby.vo.SkillRadarVO;

import java.util.List;

public interface PlayerSkillAssessmentService {

    SkillRadarVO getLatestRadarDataByPlayerId(Long playerId);

    PlayerSkillAssessmentVO getLatestAssessmentByPlayerId(Long playerId);

    List<PlayerSkillAssessmentVO> getAssessmentHistoryByPlayerId(Long playerId);

    boolean saveAssessment(PlayerSkillAssessment assessment);
}
