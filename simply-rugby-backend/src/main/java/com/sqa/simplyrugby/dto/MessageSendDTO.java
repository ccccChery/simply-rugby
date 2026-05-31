package com.sqa.simplyrugby.dto;

import lombok.Data;

import java.util.List;

@Data
public class MessageSendDTO {
    private String messageType;
    private String targetId;
    private String title;
    private String content;
    private List<String> recipientUserIds;
}
