package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("message_recipients")
public class MessageRecipient {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long messageId;
    private Long recipientUserId;
    private String readStatus;
    private LocalDateTime readTime;
}
