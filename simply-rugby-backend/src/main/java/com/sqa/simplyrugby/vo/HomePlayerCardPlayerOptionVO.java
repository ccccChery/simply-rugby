package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class HomePlayerCardPlayerOptionVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long playerId;

    private String nickName;

    private String memberCategory;

    private String position;
}
