package com.sqa.simplyrugby.dto;

import lombok.Data;

import java.util.List;

@Data
public class TrainingAttendanceSaveDTO {
    private Long trainingId;
    private List<TrainingAttendanceMemberSaveDTO> members;
}
