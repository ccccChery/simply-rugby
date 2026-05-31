package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
@TableName("match_player_performances")
public class MatchPlayerPerformance {

    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long fixtureId;
    private Long playerId;
    private Long coachId;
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
}
