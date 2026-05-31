package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class HomePlayerCardPublicVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long playerId;

    private String nickName;

    private String memberCategory;

    private String position;

    private String tagline;

    private Integer passingStandard;

    private Integer passingSpin;

    private Integer passingPop;

    private Integer tacklingFront;

    private Integer tacklingRear;

    private Integer tacklingSide;

    private Integer tacklingScrabble;

    private Integer kickingDrop;

    private Integer kickingPunt;

    private Integer kickingGrubber;

    private Integer kickingGoal;
}
