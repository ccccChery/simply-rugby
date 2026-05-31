package com.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqa.simplyrugby.dto.FixtureSaveDTO;
import com.sqa.simplyrugby.dto.FixtureSquadSaveDTO;
import com.sqa.simplyrugby.dto.FixtureRecordUpdateDTO;
import com.sqa.simplyrugby.entity.Fixture;
import com.sqa.simplyrugby.entity.MatchPlayerPerformance;
import com.sqa.simplyrugby.vo.FixtureCardVO;
import com.sqa.simplyrugby.vo.FixtureDetailVO;
import com.sqa.simplyrugby.vo.FixturePlayerOptionVO;
import com.sqa.simplyrugby.vo.FixtureTeamOptionVO;
import com.sqa.simplyrugby.vo.MatchPerformanceDetailVO;

import java.util.List;

public interface FixtureService extends IService<Fixture> {
    List<FixtureCardVO> getVisibleFixtures();
    FixtureDetailVO getFixtureDetail(Long id, boolean publicView);
    MatchPerformanceDetailVO getPerformanceDetail(Long fixtureId, Long playerId, boolean publicView);
    List<FixtureTeamOptionVO> getTeamOptions();
    List<FixturePlayerOptionVO> getPlayerOptions(Long teamId);
    Integer saveFixture(FixtureSaveDTO dto);
    Integer updateMatchRecord(FixtureRecordUpdateDTO dto);
    Integer saveFixtureSquad(FixtureSquadSaveDTO dto);
    Integer savePerformance(MatchPlayerPerformance performance);
}
