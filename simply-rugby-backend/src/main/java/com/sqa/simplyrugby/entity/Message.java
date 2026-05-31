package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("messages")
public class Message {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long senderUserId;
    private String messageType;
    private String title;
    private String content;
    private LocalDateTime createdTime;
}
