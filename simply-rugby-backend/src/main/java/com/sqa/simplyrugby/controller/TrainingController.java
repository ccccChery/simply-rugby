package com.sqa.simplyrugby.controller;

import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.dto.TrainingAttendanceSaveDTO;
import com.sqa.simplyrugby.dto.TrainingSaveDTO;
import com.sqa.simplyrugby.service.TrainingService;
import com.sqa.simplyrugby.vo.TrainingCardVO;
import com.sqa.simplyrugby.vo.TrainingDetailVO;
import com.sqa.simplyrugby.vo.TrainingPlayerOptionVO;
import com.sqa.simplyrugby.vo.TrainingTeamOptionVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/training")
public class TrainingController {

    @Resource
    private TrainingService trainingService;

    @GetMapping("/list")
    public Result<List<TrainingCardVO>> getList() {
        return Result.success(trainingService.getVisibleTrainings());
    }

    @GetMapping("/{id}")
    public Result<TrainingDetailVO> getDetail(@PathVariable Long id) {
        TrainingDetailVO detail = trainingService.getTrainingDetail(id);
        if (detail == null) {
            return Result.failed("No permission or training not found.");
        }
        return Result.success(detail);
    }

    @GetMapping("/options/teams")
    public Result<List<TrainingTeamOptionVO>> getTeamOptions() {
        return Result.success(trainingService.getTeamOptions());
    }

    @GetMapping("/options/players")
    public Result<List<TrainingPlayerOptionVO>> getPlayerOptions(@RequestParam Long teamId,
                                                                 @RequestParam(required = false) Long trainingId) {
        return Result.success(trainingService.getPlayerOptions(teamId, trainingId));
    }

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody TrainingSaveDTO dto) {
        Integer status = trainingService.saveTraining(dto);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Team, title, start time, end time, venue, and at least one selected player are required.");
        }
        if (status == 2) {
            return Result.failed("Only the arranging coach can manage this training, and new training can only be created for your current team.");
        }
        if (status == 3) {
            return Result.failed("Training not found.");
        }
        if (status == 4) {
            return Result.failed("Selected team was not found.");
        }
        if (status == 5) {
            return Result.failed("One or more selected players do not belong to this team.");
        }
        if (status == 6) {
            return Result.failed("End time must be later than start time.");
        }
        if (status == 7) {
            return Result.failed("Every present player must have attended minutes greater than 0 and a training comment before the session can be marked as completed.");
        }
        return Result.failed("Unable to save this training right now.");
    }

    @PostMapping("/attendance/save")
    public Result<Boolean> saveAttendance(@RequestBody TrainingAttendanceSaveDTO dto) {
        Integer status = trainingService.saveAttendance(dto);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Training and attendance members are required.");
        }
        if (status == 2) {
            return Result.failed("Only the arranging coach can manage attendance for this training.");
        }
        if (status == 3) {
            return Result.failed("Training not found.");
        }
        if (status == 4) {
            return Result.failed("One or more selected players are not part of this training.");
        }
        return Result.failed("Unable to save training attendance right now.");
    }
}
