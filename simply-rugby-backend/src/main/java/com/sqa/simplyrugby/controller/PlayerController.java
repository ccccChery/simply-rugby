package com.sqa.simplyrugby.controller;

import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.entity.Player;
import com.sqa.simplyrugby.entity.PlayerSkillAssessment;
import com.sqa.simplyrugby.service.PlayerService;
import com.sqa.simplyrugby.service.PlayerSkillAssessmentService;
import com.sqa.simplyrugby.vo.PlayerPublicVO;
import com.sqa.simplyrugby.vo.PlayerSkillAssessmentVO;
import com.sqa.simplyrugby.vo.PlayerVO;
import com.sqa.simplyrugby.vo.SkillRadarVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/player")
public class PlayerController {

    @Autowired
    private PlayerService playerService;

    @Autowired
    private PlayerSkillAssessmentService skillAssessmentService;

    @GetMapping("/list")
    public Result<List<PlayerPublicVO>> getPlayerList() {
        return Result.success(playerService.getPublicPlayerList());
    }

    @PostMapping("/add")
    public Result<String> addPlayerProfile(@RequestBody Player player) {
        Integer status = playerService.saveOrUpdateCurrentUserProfile(player);
        if (status == 0) {
            return Result.success("Player profile saved.");
        }
        return mapPlayerProfileResult(status, "Player profile save failed.");
    }

    @PostMapping("/self/save")
    public Result<String> saveCurrentPlayerProfile(@RequestBody Player player) {
        Integer status = playerService.saveOrUpdateCurrentUserProfile(player);
        if (status == 0) {
            return Result.success("Player profile saved.");
        }
        return mapPlayerProfileResult(status, "Player profile save failed.");
    }

    @PostMapping("/updateMyProfile")
    public Result<String> updateMyProfile(@RequestBody Player player) {
        Integer status = playerService.updateMyProfile(player);
        if (status == 0) {
            return Result.success("Player profile updated.");
        }
        return mapPlayerProfileResult(status, "Player profile update failed.");
    }

    @GetMapping("/me")
    public Result<PlayerVO> getMyProfile() {
        PlayerVO playerVO = playerService.getCurrentUserProfileView();
        if (playerVO == null) {
            return Result.failed("Player profile not found.");
        }
        return Result.success(playerVO);
    }

    @GetMapping("/radar/{playerId}")
    public Result<SkillRadarVO> getPlayerRadarData(@PathVariable Long playerId) {
        SkillRadarVO radarVO = skillAssessmentService.getLatestRadarDataByPlayerId(playerId);
        return Result.success(radarVO);
    }

    @GetMapping("/assessment/latest/{playerId}")
    public Result<PlayerSkillAssessmentVO> getLatestAssessment(@PathVariable Long playerId) {
        PlayerSkillAssessmentVO assessmentVO = skillAssessmentService.getLatestAssessmentByPlayerId(playerId);
        if (assessmentVO == null) {
            return Result.failed("No permission or assessment not found.");
        }
        return Result.success(assessmentVO);
    }

    @GetMapping("/assessment/history/{playerId}")
    public Result<List<PlayerSkillAssessmentVO>> getAssessmentHistory(@PathVariable Long playerId) {
        List<PlayerSkillAssessmentVO> history = skillAssessmentService.getAssessmentHistoryByPlayerId(playerId);
        if (history.isEmpty()) {
            return Result.success(history);
        }
        return Result.success(history);
    }

    @PostMapping("/assessment/save")
    public Result<String> saveAssessment(@RequestBody PlayerSkillAssessment assessment) {
        boolean success = skillAssessmentService.saveAssessment(assessment);
        if (success) {
            return Result.success("Assessment saved.");
        }
        return Result.failed("Assessment save failed.");
    }

    @GetMapping("/{id}")
    public Result<?> getPlayerProfile(@PathVariable Long id) {
        return Result.success(playerService.getPlayerProfileView(id));
    }

    private Result<String> mapPlayerProfileResult(Integer status, String fallbackMessage) {
        if (status != null && status == 1) {
            return Result.failed("You must be logged in to update player details.");
        }
        if (status != null && status == 2) {
            return Result.failed("Player profile not found.");
        }
        if (status != null && status == 11) {
            return Result.failed("Doctor telephone format is invalid.");
        }
        if (status != null && status == 12) {
            return Result.failed("Next of kin telephone format is invalid.");
        }
        if (status != null && status == 13) {
            return Result.failed("Guardian 1 telephone format is invalid.");
        }
        if (status != null && status == 14) {
            return Result.failed("Guardian 2 telephone format is invalid.");
        }
        return Result.failed(fallbackMessage);
    }
}
