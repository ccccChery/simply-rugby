package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class TeamCoachOptionVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    private String nickName;
    private String email;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long assignedTeamId;
    private String assignedTeamName;
}
