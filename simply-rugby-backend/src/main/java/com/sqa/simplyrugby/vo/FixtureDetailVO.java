package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.List;

@Data
public class FixtureDetailVO {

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
    private String competition;
    private String referee;
    private String weather;
    private String summary;
    private String result;
    private Integer firstHalfOurScore;
    private Integer firstHalfOpponentScore;
    private String firstHalfComments;
    private Integer secondHalfOurScore;
    private Integer secondHalfOpponentScore;
    private String secondHalfComments;
    private String status;
    private String notes;
    private Integer ourScore;
    private Integer opponentScore;
    private boolean canEditFixture;
    private boolean canEditMatchRecord;
    private boolean canViewPerformance;
    private boolean canEditPerformance;
    private boolean canManageSquad;
    private List<FixtureSquadPlayerVO> squadPlayers;
    private List<MatchPlayerPerformanceVO> performances;
}
