package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.util.List;

@Data
public class TeamDetailVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String name;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long sectionId;
    private String sectionName;
    private String sectionType;
    private String ageGroup;
    private String description;
    private String status;
    private Boolean canEdit;
    private Boolean canManageCoaches;
    private Boolean canDelete;
    private List<TeamCoachVO> coaches;
    private List<TeamPlayerVO> players;
}
