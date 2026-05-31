package com.sqa.simplyrugby.dto;

import lombok.Data;

@Data
public class MembershipChangeRequestApplyDTO {
    private String targetRole;
    private String reason;
    private String requestPayload;
}
