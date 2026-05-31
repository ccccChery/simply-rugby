package com.sqa.simplyrugby.dto;

import lombok.Data;

@Data
public class TrainingAttendanceMemberSaveDTO {
    private Long playerId;
    private String attendanceStatus;
    private Integer attendanceMinutes;
    private String remarks;
}
