package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UserManageVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String sruNumber;
    private String email;
    private String role;
    private String nickName;
    private LocalDate dob;
    private String address;
    private String postcode;
    private String telNumber;
    private String mobileNumber;
    private String avatar;
    private String status;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long systemRoleId;
    private String systemRoleName;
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
