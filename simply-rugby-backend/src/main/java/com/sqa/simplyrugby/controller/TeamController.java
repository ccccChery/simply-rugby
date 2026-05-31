package com.sqa.simplyrugby.controller;

import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.dto.TeamSaveDTO;
import com.sqa.simplyrugby.service.TeamService;
import com.sqa.simplyrugby.vo.TeamCardVO;
import com.sqa.simplyrugby.vo.TeamCoachOptionVO;
import com.sqa.simplyrugby.vo.TeamDetailVO;
import com.sqa.simplyrugby.vo.TeamPlayerOptionVO;
import com.sqa.simplyrugby.vo.TeamSectionOptionVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/team")
public class TeamController {

    @Resource
    private TeamService teamService;

    @GetMapping("/list")
    public Result<List<TeamCardVO>> getList() {
        return Result.success(teamService.getVisibleTeams());
    }

    @GetMapping("/{id}")
    public Result<TeamDetailVO> getDetail(@PathVariable Long id) {
        TeamDetailVO detail = teamService.getTeamDetail(id);
        if (detail == null) {
            return Result.failed("No permission or team not found.");
        }
        return Result.success(detail);
    }

    @GetMapping("/options/coaches")
    public Result<List<TeamCoachOptionVO>> getCoachOptions(@RequestParam(required = false) Long teamId) {
        return Result.success(teamService.getCoachOptions(teamId));
    }

    @GetMapping("/options/sections")
    public Result<List<TeamSectionOptionVO>> getSectionOptions() {
        return Result.success(teamService.getSectionOptions());
    }

    @GetMapping("/options/players")
    public Result<List<TeamPlayerOptionVO>> getPlayerOptions(@RequestParam(required = false) Long teamId) {
        return Result.success(teamService.getPlayerOptions(teamId));
    }

    @GetMapping("/public/list")
    public Result<List<TeamCardVO>> getPublicList() {
        return Result.success(teamService.getVisibleTeams());
    }

    @GetMapping("/public/{id}")
    public Result<TeamDetailVO> getPublicDetail(@PathVariable Long id) {
        TeamDetailVO detail = teamService.getTeamDetail(id);
        if (detail == null) {
            return Result.failed("Team not found.");
        }
        return Result.success(detail);
    }

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody TeamSaveDTO dto) {
        Integer status = teamService.saveTeam(dto);
        if (status == 0) {
            return Result.success();
        }
        if (status == 7) {
            return Result.failed("No permission.");
        }
        if (status == 1) {
            return Result.failed("Team name is required.");
        }
        if (status == 11) {
            return Result.failed("Please choose a valid section for this team.");
        }
        if (status == 2) {
            return Result.failed("Each team must have at least three coaches.");
        }
        if (status == 3) {
            return Result.failed("Each team must have exactly one head coach.");
        }
        if (status == 4) {
            return Result.failed("Coach selections must be unique.");
        }
        if (status == 5) {
            return Result.failed("Only active non-player coach accounts can join a coaching group.");
        }
        if (status == 6) {
            return Result.failed("Only active player or junior player members can be assigned to a team.");
        }
        if (status == 12) {
            return Result.failed("Selected players must match the chosen section.");
        }
        if (status == 13) {
            return Result.failed("Players already assigned to another team cannot be selected here.");
        }
        if (status == 8) {
            return Result.failed("Team not found.");
        }
        if (status == 9) {
            return Result.failed("Team name already exists.");
        }
        if (status == 10) {
            return Result.failed("Each coach can belong to only one team.");
        }
        return Result.failed();
    }

    @PostMapping("/delete")
    public Result<Boolean> delete(@RequestParam Long id) {
        Integer status = teamService.deleteTeam(id);
        if (status == 0) {
            return Result.success();
        }
        if (status == 7) {
            return Result.failed("No permission.");
        }
        if (status == 8) {
            return Result.failed("Team not found.");
        }
        if (status == 14) {
            return Result.failed("This team cannot be deleted because scheduled or completed fixture records are still linked to it.");
        }
        if (status == 15) {
            return Result.failed("This team cannot be deleted because training records are still linked to it.");
        }
        return Result.failed("Unable to delete this team right now.");
    }
}
