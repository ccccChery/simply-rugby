package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("assessment_sessions")
public class AssessmentSession {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long playerId;
    private Long assessedBy;
    private LocalDate assessmentDate;
    private String overallComments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
