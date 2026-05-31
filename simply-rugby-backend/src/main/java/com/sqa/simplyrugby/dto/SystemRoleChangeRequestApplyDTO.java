package com.sqa.simplyrugby.dto;

import lombok.Data;

@Data
public class SystemRoleChangeRequestApplyDTO {
    private String targetSystemRole;
    private String memberCategoryContext;
    private String reason;
}
