package com.sqa.simplyrugby.controller;

import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.dto.MessageSendDTO;
import com.sqa.simplyrugby.service.MessageService;
import com.sqa.simplyrugby.vo.MessageComposeMetaVO;
import com.sqa.simplyrugby.vo.MessageDetailVO;
import com.sqa.simplyrugby.vo.MessageInboxVO;
import com.sqa.simplyrugby.vo.MessageRecipientOptionVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/message")
public class MessageController {

    @Resource
    private MessageService messageService;

    @GetMapping("/list")
    public Result<List<MessageInboxVO>> getList() {
        return Result.success(messageService.getInbox());
    }

    @GetMapping("/{recipientId}")
    public Result<MessageDetailVO> getDetail(@PathVariable Long recipientId) {
        MessageDetailVO detail = messageService.getMessageDetail(recipientId);
        if (detail == null) {
            return Result.failed("No permission or message not found.");
        }
        return Result.success(detail);
    }

    @GetMapping("/compose-meta")
    public Result<MessageComposeMetaVO> getComposeMeta() {
        return Result.success(messageService.getComposeMeta());
    }

    @GetMapping("/options/recipients")
    public Result<List<MessageRecipientOptionVO>> getRecipientOptions(@RequestParam String messageType,
                                                                      @RequestParam(required = false) Long targetId) {
        return Result.success(messageService.getRecipientOptions(messageType, targetId));
    }

    @GetMapping("/unread-count")
    public Result<Integer> getUnreadCount() {
        return Result.success(messageService.getUnreadCount());
    }

    @PostMapping("/send")
    public Result<Boolean> send(@RequestBody MessageSendDTO dto) {
        Integer status = messageService.sendMessage(dto);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Recipients, title, and content are required.");
        }
        if (status == 2) {
            return Result.failed("You do not have permission to send this type of message.");
        }
        if (status == 3) {
            return Result.failed("One or more recipients are not valid for this message.");
        }
        return Result.failed("Unable to send this message right now.");
    }
}
