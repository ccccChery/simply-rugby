package com.sqa.simplyrugby.service;

import com.sqa.simplyrugby.dto.TrainingAttendanceSaveDTO;
import com.sqa.simplyrugby.dto.TrainingSaveDTO;
import com.sqa.simplyrugby.vo.TrainingCardVO;
import com.sqa.simplyrugby.vo.TrainingDetailVO;
import com.sqa.simplyrugby.vo.TrainingPlayerOptionVO;
import com.sqa.simplyrugby.vo.TrainingTeamOptionVO;

import java.util.List;

public interface TrainingService {
    List<TrainingCardVO> getVisibleTrainings();

    TrainingDetailVO getTrainingDetail(Long id);

    List<TrainingTeamOptionVO> getTeamOptions();

    List<TrainingPlayerOptionVO> getPlayerOptions(Long teamId, Long trainingId);

    Integer saveTraining(TrainingSaveDTO dto);

    Integer saveAttendance(TrainingAttendanceSaveDTO dto);
}
