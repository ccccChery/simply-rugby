package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class FixtureTeamOptionVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    private String name;
    private String ageGroup;
}
