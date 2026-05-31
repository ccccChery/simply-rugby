package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class TeamPlayerVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long playerId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    private String nickName;
    private String sruNumber;
    private String memberCategory;
    private String position;
    private String squadGroup;
}
