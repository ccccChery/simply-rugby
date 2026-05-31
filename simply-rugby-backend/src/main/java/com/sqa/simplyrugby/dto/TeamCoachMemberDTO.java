package com.sqa.simplyrugby.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class TeamCoachMemberDTO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long coachUserId;
    private String coachRole;
}
