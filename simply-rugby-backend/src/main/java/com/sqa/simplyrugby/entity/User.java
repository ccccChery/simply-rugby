package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("users")
public class User {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String sruNumber;
    private String email;
    private String password;
    private String salt;

    // Membership category is stored on the user row; RBAC system roles live in users_roles/roles.
    @TableField("member_category")
    private String role;

    private String nickName;
    private LocalDate dob;
    private String address;
    private String postcode;
    private String telNumber;
    private String mobileNumber;
    private String avatar = "images/default-avatar.png";
    private String status;
}
