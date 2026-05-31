package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class PublicHomeFixtureVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long fixtureId;

    private String teamName;

    private String opponent;

    private String matchDate;

    private String venue;

    private String homeAway;
}
