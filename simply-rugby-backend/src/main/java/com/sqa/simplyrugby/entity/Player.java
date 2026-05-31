package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
@TableName("players")
public class Player {

    @JsonSerialize(using = ToStringSerializer.class)
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private String position;
    private String squadGroup;

    private String medicalConditions;
    private String doctorName;
    private String doctorTel;
    private String doctorAddress;

    private String nextOfKinName;
    private String nextOfKinTel;

    private String guardianName1;
    private String guardianRelationship1;
    private String guardianAddress1;
    private String guardianTel1;
    private String guardianName2;
    private String guardianRelationship2;
    private String guardianAddress2;
    private String guardianTel2;
}
