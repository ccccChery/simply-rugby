package com.sqa.simplyrugby.controller;

import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.service.PlayerService;
import com.sqa.simplyrugby.service.PlayerSkillAssessmentService;
import com.sqa.simplyrugby.vo.PlayerPublicVO;
import com.sqa.simplyrugby.vo.SkillRadarVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/public/player")
public class PublicPlayerController {

    @Autowired
    private PlayerService playerService;

    @Autowired
    private PlayerSkillAssessmentService skillAssessmentService;

    @GetMapping("/list")
    public Result<List<PlayerPublicVO>> getPlayerList() {
        return Result.success(playerService.getPublicPlayerList());
    }

    @GetMapping("/{id}")
    public Result<PlayerPublicVO> getPlayerProfile(@PathVariable Long id) {
        return Result.success(playerService.getPlayerProfileView(id));
    }

    @GetMapping("/radar/{playerId}")
    public Result<SkillRadarVO> getPlayerRadarData(@PathVariable Long playerId) {
        return Result.success(skillAssessmentService.getLatestRadarDataByPlayerId(playerId));
    }
}
