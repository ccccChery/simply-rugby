package com.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqa.simplyrugby.dto.TeamSaveDTO;
import com.sqa.simplyrugby.entity.Team;
import com.sqa.simplyrugby.vo.TeamCardVO;
import com.sqa.simplyrugby.vo.TeamCoachOptionVO;
import com.sqa.simplyrugby.vo.TeamDetailVO;
import com.sqa.simplyrugby.vo.TeamPlayerOptionVO;
import com.sqa.simplyrugby.vo.TeamSectionOptionVO;

import java.util.List;

public interface TeamService extends IService<Team> {
    List<TeamCardVO> getVisibleTeams();

    TeamDetailVO getTeamDetail(Long id);

    List<TeamCoachOptionVO> getCoachOptions(Long teamId);

    List<TeamSectionOptionVO> getSectionOptions();

    List<TeamPlayerOptionVO> getPlayerOptions(Long teamId);

    Integer saveTeam(TeamSaveDTO dto);

    Integer deleteTeam(Long id);
}
