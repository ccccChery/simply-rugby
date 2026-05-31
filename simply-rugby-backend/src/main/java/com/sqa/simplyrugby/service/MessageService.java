package com.sqa.simplyrugby.service;

import com.sqa.simplyrugby.dto.MessageSendDTO;
import com.sqa.simplyrugby.vo.MessageComposeMetaVO;
import com.sqa.simplyrugby.vo.MessageDetailVO;
import com.sqa.simplyrugby.vo.MessageInboxVO;
import com.sqa.simplyrugby.vo.MessageRecipientOptionVO;

import java.util.List;

public interface MessageService {
    List<MessageInboxVO> getInbox();
    MessageDetailVO getMessageDetail(Long recipientId);
    MessageComposeMetaVO getComposeMeta();
    List<MessageRecipientOptionVO> getRecipientOptions(String messageType, Long targetId);
    Integer sendMessage(MessageSendDTO dto);
    Integer getUnreadCount();
}
