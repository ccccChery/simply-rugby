package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SystemRoleChangeRequestVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    private String nickName;

    private String email;

    private String currentRoleName;

    private String targetRoleName;

    private String memberCategoryContext;

    private String status;

    private String reason;

    private String reviewNote;

    private LocalDateTime requestedAt;

    private LocalDateTime reviewedAt;
}
