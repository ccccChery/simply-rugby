package com.sqa.simplyrugby.vo;

import lombok.Data;
import java.util.List;

@Data
public class SkillRadarVO {

    // 身份锚点
    private Long playerId;
    private String assessmentDate; // 评估日期（前端页面通常需要显示这是哪天的体检报告）

    // 极其核心的“三管齐下”数据通道：直接把扁平字段打包成前端图表最爱的数组格式

    // 传球雷达图数据源: [standard, spin, pop]
    private List<Integer> passingScores;

    // 擒抱雷达图数据源: [front, rear, side, scrabble]
    private List<Integer> tacklingScores;

    // 踢球雷达图数据源: [drop, punt, grubber, goal]
    private List<Integer> kickingScores;
}