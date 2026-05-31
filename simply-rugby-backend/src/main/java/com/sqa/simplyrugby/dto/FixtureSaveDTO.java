package com.sqa.simplyrugby.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FixtureSaveDTO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long teamId;

    private String opponent;
    private LocalDateTime matchDate;
    private String venue;
    private String homeAway;
    private String status;
    private String notes;
    private Integer ourScore;
    private Integer opponentScore;
}
