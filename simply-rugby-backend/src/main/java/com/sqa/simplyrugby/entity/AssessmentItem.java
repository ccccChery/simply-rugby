package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("assessment_items")
public class AssessmentItem {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long sessionId;
    private String skillType;
    private String skillItem;
    private Integer score;
    private String comments;
}
