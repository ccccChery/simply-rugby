package com.sqa.simplyrugby.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.List;

@Data
public class TeamSaveDTO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String name;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long sectionId;
    private String ageGroup;
    private String description;
    private String status;
    private List<TeamCoachMemberDTO> coaches;
    @JsonSerialize(contentUsing = ToStringSerializer.class)
    private List<Long> playerIds;
}
