package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.List;

@Data
public class TrainingDetailVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long teamId;
    private String teamName;
    private String teamAgeGroup;
    private String coachName;
    private String title;
    private String trainingDate;
    private String endTime;
    private String venue;
    private String focus;
    private String activities;
    private String accidentsInjuries;
    private String notes;
    private String status;
    private boolean canEditTraining;
    private boolean canManageAttendance;
    private List<TrainingAttendanceVO> participants;
}
