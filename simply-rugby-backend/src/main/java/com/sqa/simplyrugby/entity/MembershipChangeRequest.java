package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("membership_change_requests")
public class MembershipChangeRequest {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private String currentRole;

    private String targetRole;

    private String status;

    private String reason;

    private String requestPayload;

    private String reviewNote;

    private Long reviewedBy;

    private LocalDateTime requestedAt;

    private LocalDateTime reviewedAt;
}
