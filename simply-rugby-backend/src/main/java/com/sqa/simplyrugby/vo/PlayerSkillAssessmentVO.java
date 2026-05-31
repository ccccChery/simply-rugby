package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class PlayerSkillAssessmentVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long playerId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long coachId;

    private String coachName;

    private String assessmentDate;

    private Integer passingStandard;
    private Integer passingSpin;
    private Integer passingPop;
    private String passingComments;

    private Integer tacklingFront;
    private Integer tacklingRear;
    private Integer tacklingSide;
    private Integer tacklingScrabble;
    private String tacklingComments;

    private Integer kickingDrop;
    private Integer kickingPunt;
    private Integer kickingGrubber;
    private Integer kickingGoal;
    private String kickingComments;

    private Double overallScore;

    private String comments;

    private boolean editable;
}
