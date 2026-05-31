package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class TeamCoachVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long coachUserId;
    private String coachName;
    private String coachEmail;
    private String coachRole;
}
