package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;

@Data
@TableName("player_skill_assessments")
public class PlayerSkillAssessment {

    // 核心主键
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    // 身份外键
    private Long playerId; // 关联被评估的球员
    private Long coachId;  // 关联打分的教练

    // --- 传球 (Passing - 3维) ---
    private Integer passingStandard;
    private Integer passingSpin;
    private Integer passingPop;
    private String passingComments;

    // --- 擒抱 (Tackling - 4维) ---
    private Integer tacklingFront;
    private Integer tacklingRear;
    private Integer tacklingSide;
    private Integer tacklingScrabble;
    private String tacklingComments;

    // --- 踢球 (Kicking - 4维) ---
    private Integer kickingDrop;
    private Integer kickingPunt;
    private Integer kickingGrubber;
    private Integer kickingGoal;
    private String kickingComments;

    // 补充信息
    private String comments;
    private LocalDate assessmentDate;
}
