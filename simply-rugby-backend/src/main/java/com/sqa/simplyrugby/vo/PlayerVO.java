package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PlayerVO extends PlayerPublicVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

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

    private String email;

    private String mobileNumber;

    private String telNumber;

    private String address;

    private String postcode;
}
