package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class FixtureSquadPlayerVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long playerId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long performanceId;

    private String nickName;
    private String memberCategory;
    private String squadStatus;
    private String position;
    private Boolean starter;
    private Boolean played;
    private Integer minutesPlayed;
    private Boolean hasPerformance;
    private Boolean selected;
}
