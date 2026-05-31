package com.sqa.simplyrugby.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class MessageDetailVO {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long recipientId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long messageId;
    private String messageType;
    private String title;
    private String content;
    private String senderName;
    private String senderSystemRole;
    private String createdTime;
    private boolean read;
}
