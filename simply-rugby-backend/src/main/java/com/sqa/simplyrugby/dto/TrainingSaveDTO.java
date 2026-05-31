package com.sqa.simplyrugby.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TrainingSaveDTO {
    private Long id;
    private Long teamId;
    private String title;
    private LocalDateTime trainingDate;
    private LocalDateTime endTime;
    private String venue;
    private String focus;
    private String activities;
    private String accidentsInjuries;
    private String notes;
    private String status;
    private List<Long> playerIds;
}
