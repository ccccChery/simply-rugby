package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class FixtureCardVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long teamId;

    private String teamName;
    private String teamAgeGroup;
    private String opponent;
    private String matchDate;
    private String venue;
    private String homeAway;
    private String status;
    private Integer ourScore;
    private Integer opponentScore;
    private boolean canEditFixture;
    private boolean canEditPerformance;
    private boolean canEditMatchRecord;
}
