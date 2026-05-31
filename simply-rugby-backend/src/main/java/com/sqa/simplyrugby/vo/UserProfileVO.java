package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UserProfileVO {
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
    private String systemRoleName;
    private boolean admin;
}
