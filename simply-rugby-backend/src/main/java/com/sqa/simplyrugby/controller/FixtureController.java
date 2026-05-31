package com.sqa.simplyrugby.controller;

import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.dto.FixtureRecordUpdateDTO;
import com.sqa.simplyrugby.dto.FixtureSaveDTO;
import com.sqa.simplyrugby.dto.FixtureSquadSaveDTO;
import com.sqa.simplyrugby.entity.MatchPlayerPerformance;
import com.sqa.simplyrugby.service.FixtureService;
import com.sqa.simplyrugby.vo.FixtureCardVO;
import com.sqa.simplyrugby.vo.FixtureDetailVO;
import com.sqa.simplyrugby.vo.FixturePlayerOptionVO;
import com.sqa.simplyrugby.vo.FixtureTeamOptionVO;
import com.sqa.simplyrugby.vo.MatchPerformanceDetailVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/fixture")
public class FixtureController {

    @Resource
    private FixtureService fixtureService;

    @GetMapping("/list")
    public Result<List<FixtureCardVO>> getList() {
        return Result.success(fixtureService.getVisibleFixtures());
    }

    @GetMapping("/{id}")
    public Result<FixtureDetailVO> getDetail(@PathVariable Long id) {
        FixtureDetailVO detail = fixtureService.getFixtureDetail(id, false);
        if (detail == null) {
            return Result.failed("Fixture not found.");
        }
        return Result.success(detail);
    }

    @GetMapping("/performance/detail")
    public Result<MatchPerformanceDetailVO> getPerformanceDetail(@RequestParam Long fixtureId, @RequestParam Long playerId) {
        MatchPerformanceDetailVO detail = fixtureService.getPerformanceDetail(fixtureId, playerId, false);
        if (detail == null) {
            return Result.failed("Performance record not found or permission denied.");
        }
        return Result.success(detail);
    }

    @GetMapping("/public/list")
    public Result<List<FixtureCardVO>> getPublicList() {
        return Result.success(fixtureService.getVisibleFixtures());
    }

    @GetMapping("/public/{id}")
    public Result<FixtureDetailVO> getPublicDetail(@PathVariable Long id) {
        FixtureDetailVO detail = fixtureService.getFixtureDetail(id, true);
        if (detail == null) {
            return Result.failed("Fixture not found.");
        }
        return Result.success(detail);
    }

    @GetMapping("/public/performance/detail")
    public Result<MatchPerformanceDetailVO> getPublicPerformanceDetail(@RequestParam Long fixtureId, @RequestParam Long playerId) {
        MatchPerformanceDetailVO detail = fixtureService.getPerformanceDetail(fixtureId, playerId, true);
        if (detail == null) {
            return Result.failed("Performance record not found.");
        }
        return Result.success(detail);
    }

    @GetMapping("/options/teams")
    public Result<List<FixtureTeamOptionVO>> getTeamOptions() {
        return Result.success(fixtureService.getTeamOptions());
    }

    @GetMapping("/options/players")
    public Result<List<FixturePlayerOptionVO>> getPlayerOptions(@RequestParam Long teamId) {
        return Result.success(fixtureService.getPlayerOptions(teamId));
    }

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody FixtureSaveDTO dto) {
        Integer status = fixtureService.saveFixture(dto);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Team, opponent, match date, venue, and home/away are required.");
        }
        if (status == 2) {
            return Result.failed("Only schedule assistant accounts can manage fixtures.");
        }
        if (status == 3) {
            return Result.failed("Selected team was not found.");
        }
        if (status == 4) {
            return Result.failed("Fixture not found.");
        }
        if (status == 5) {
            return Result.failed("Cannot change the team after player performances have been recorded.");
        }
        if (status == 6) {
            return Result.failed("Only scheduled fixtures can be updated by schedule assistants.");
        }
        return Result.failed("Unable to save this fixture right now.");
    }

    @PostMapping("/record/save")
    public Result<Boolean> saveRecord(@RequestBody FixtureRecordUpdateDTO dto) {
        Integer status = fixtureService.updateMatchRecord(dto);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Fixture, status, and valid score values are required.");
        }
        if (status == 2) {
            return Result.failed("Only schedule assistant accounts can update match records for this fixture.");
        }
        if (status == 3) {
            return Result.failed("Fixture not found.");
        }
        if (status == 4) {
            return Result.failed("Completed matches must include the final score.");
        }
        if (status == 5) {
            return Result.failed("If you enter half-time scores, all first-half and second-half score fields must be completed.");
        }
        if (status == 6) {
            return Result.failed("The first-half and second-half scores must add up to the final score.");
        }
        if (status == 7) {
            return Result.failed("A fixture cannot be marked as completed before its scheduled match time.");
        }
        return Result.failed("Unable to save this match record right now.");
    }

    @PostMapping("/squad/save")
    public Result<Boolean> saveSquad(@RequestBody FixtureSquadSaveDTO dto) {
        Integer status = fixtureService.saveFixtureSquad(dto);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Fixture and at least one valid squad member are required.");
        }
        if (status == 2) {
            return Result.failed("Only assigned coaches can manage the matchday squad for this fixture.");
        }
        if (status == 3) {
            return Result.failed("Fixture not found.");
        }
        if (status == 4) {
            return Result.failed("One or more selected players do not belong to this fixture team.");
        }
        if (status == 5) {
            return Result.failed("Selected squad players must be unique.");
        }
        return Result.failed("Unable to save this matchday squad right now.");
    }

    @PostMapping("/performance/save")
    public Result<Boolean> savePerformance(@RequestBody MatchPlayerPerformance performance) {
        Integer status = fixtureService.savePerformance(performance);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Fixture and player are required.");
        }
        if (status == 2) {
            return Result.failed("Only coaches assigned to this team can record match performance.");
        }
        if (status == 3) {
            return Result.failed("Fixture not found.");
        }
        if (status == 4) {
            return Result.failed("Player not found.");
        }
        if (status == 5) {
            return Result.failed("Selected player does not belong to this fixture team.");
        }
        return Result.failed("Unable to save this player performance right now.");
    }
}
