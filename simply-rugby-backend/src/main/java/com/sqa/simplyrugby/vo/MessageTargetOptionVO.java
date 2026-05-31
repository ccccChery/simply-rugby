package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class MessageTargetOptionVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long targetId;
    private String label;
    private String meta;
}
