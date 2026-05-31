package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class TrainingCardVO {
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
    private String status;
    private Integer participantCount;
    private boolean canEdit;
    private boolean canManageAttendance;
}
