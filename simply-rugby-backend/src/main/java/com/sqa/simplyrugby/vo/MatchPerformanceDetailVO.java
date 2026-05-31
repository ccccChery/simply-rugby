package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class MatchPerformanceDetailVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long fixtureId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long teamId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long playerId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long coachId;

    private String fixtureTeamName;
    private String opponent;
    private String fixtureDate;
    private String venue;
    private String status;
    private String playerName;
    private String memberCategory;
    private String coachName;
    private String position;
    private Boolean starter;
    private Integer minutesPlayed;
    private Integer tries;
    private Integer assists;
    private Integer tacklesMade;
    private Integer kicks;
    private Integer yellowCards;
    private Integer redCards;
    private Integer penaltiesConceded;
    private Integer lineBreaks;
    private Integer turnoversWon;
    private String comments;
    private boolean canView;
    private boolean canEdit;
}
