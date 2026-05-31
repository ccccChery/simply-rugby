package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("fixture_records")
public class FixtureRecord {

    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long fixtureId;
    private Integer ourScore;
    private Integer opponentScore;
    private String competition;
    private String referee;
    private String weather;
    private String summary;
    private String notes;
    private Long recordedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
