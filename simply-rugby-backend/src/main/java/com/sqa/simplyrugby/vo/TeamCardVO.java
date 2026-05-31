package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class TeamCardVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private String name;
    private String sectionName;
    private String sectionType;
    private String ageGroup;
    private String description;
    private String status;
    private String headCoachName;
    private Integer coachCount;
    private Integer playerCount;
    private Boolean canEdit;
    private Boolean canManageCoaches;
    private Boolean canDelete;
}
