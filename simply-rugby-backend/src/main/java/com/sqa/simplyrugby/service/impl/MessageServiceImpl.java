package com.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.dto.MessageSendDTO;
import com.sqa.simplyrugby.entity.Fixture;
import com.sqa.simplyrugby.entity.Message;
import com.sqa.simplyrugby.entity.MessageRecipient;
import com.sqa.simplyrugby.entity.Training;
import com.sqa.simplyrugby.mapper.FixtureMapper;
import com.sqa.simplyrugby.mapper.MessageMapper;
import com.sqa.simplyrugby.mapper.MessageRecipientMapper;
import com.sqa.simplyrugby.mapper.TeamCoachMapper;
import com.sqa.simplyrugby.mapper.TrainingMapper;
import com.sqa.simplyrugby.mapper.UserMapper;
import com.sqa.simplyrugby.service.MessageService;
import com.sqa.simplyrugby.vo.MessageComposeMetaVO;
import com.sqa.simplyrugby.vo.MessageDetailVO;
import com.sqa.simplyrugby.vo.MessageInboxVO;
import com.sqa.simplyrugby.vo.MessageRecipientOptionVO;
import com.sqa.simplyrugby.vo.MessageTargetOptionVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class MessageServiceImpl implements MessageService {
    private static final String MESSAGE_TYPE_GENERAL = "GENERAL_NOTICE";
    private static final String MESSAGE_TYPE_TRAINING = "TRAINING_REMINDER";
    private static final String MESSAGE_TYPE_FIXTURE = "FIXTURE_REMINDER";
    private static final Set<String> ALLOWED_MESSAGE_TYPES = Set.of(
            "GENERAL_NOTICE",
            "TRAINING_REMINDER",
            "FIXTURE_REMINDER"
    );
    private static final String READ_STATUS_UNREAD = "UNREAD";
    private static final String READ_STATUS_READ = "READ";

    @Resource
    private MessageMapper messageMapper;

    @Resource
    private MessageRecipientMapper messageRecipientMapper;

    @Resource
    private TrainingMapper trainingMapper;

    @Resource
    private FixtureMapper fixtureMapper;

    @Resource
    private TeamCoachMapper teamCoachMapper;

    @Resource
    private UserMapper userMapper;

    @Override
    public List<MessageInboxVO> getInbox() {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return List.of();
        }
        return messageMapper.selectInboxByUserId(currentUserId);
    }

    @Override
    @Transactional
    public MessageDetailVO getMessageDetail(Long recipientId) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null || recipientId == null) {
            return null;
        }
        MessageDetailVO detail = messageMapper.selectDetailByRecipientId(recipientId, currentUserId);
        if (detail == null) {
            return null;
        }
        if (!detail.isRead()) {
            MessageRecipient recipient = new MessageRecipient();
            recipient.setId(recipientId);
            recipient.setReadStatus(READ_STATUS_READ);
            recipient.setReadTime(LocalDateTime.now());
            messageRecipientMapper.updateById(recipient);
            detail.setRead(true);
        }
        return detail;
    }

    @Override
    public MessageComposeMetaVO getComposeMeta() {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        MessageComposeMetaVO meta = new MessageComposeMetaVO();
        List<String> allowedTypes = getAllowedMessageTypes(currentUserId);
        meta.setAllowedMessageTypes(allowedTypes);
        meta.setTrainingTargets(allowedTypes.contains(MESSAGE_TYPE_TRAINING)
                ? messageMapper.selectTrainingTargetOptions(currentUserId)
                : List.of());
        meta.setFixtureTargets(allowedTypes.contains(MESSAGE_TYPE_FIXTURE)
                ? messageMapper.selectFixtureTargetOptions()
                : List.of());
        return meta;
    }

    @Override
    public List<MessageRecipientOptionVO> getRecipientOptions(String messageType, Long targetId) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        String normalizedType = normalizeMessageType(messageType);
        if (!getAllowedMessageTypes(currentUserId).contains(normalizedType)) {
            return List.of();
        }
        return getRecipientOptionsForType(currentUserId, normalizedType, targetId);
    }

    @Override
    @Transactional
    public Integer sendMessage(MessageSendDTO dto) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return 2;
        }
        if (dto == null || isBlank(dto.getTitle()) || isBlank(dto.getContent())) {
            return 1;
        }
        String normalizedType = normalizeMessageType(dto.getMessageType());
        if (!getAllowedMessageTypes(currentUserId).contains(normalizedType)) {
            return 2;
        }
        Long targetId = parseLongId(dto.getTargetId());
        List<Long> recipientIds = normalizeRecipientIds(dto.getRecipientUserIds(), currentUserId);
        if (recipientIds.isEmpty()) {
            return 1;
        }

        List<MessageRecipientOptionVO> allowedRecipients = getRecipientOptionsForType(currentUserId, normalizedType, targetId);
        Set<Long> allowedIds = allowedRecipients.stream()
                .map(MessageRecipientOptionVO::getUserId)
                .filter(Objects::nonNull)
                .collect(HashSet::new, Set::add, Set::addAll);
        if (!allowedIds.containsAll(recipientIds)) {
            return 3;
        }

        Message message = new Message();
        message.setSenderUserId(currentUserId);
        message.setMessageType(normalizedType);
        message.setTitle(dto.getTitle().trim());
        message.setContent(dto.getContent().trim());
        message.setCreatedTime(LocalDateTime.now());
        messageMapper.insert(message);

        for (Long recipientId : recipientIds) {
            MessageRecipient recipient = new MessageRecipient();
            recipient.setMessageId(message.getId());
            recipient.setRecipientUserId(recipientId);
            recipient.setReadStatus(READ_STATUS_UNREAD);
            recipient.setReadTime(null);
            messageRecipientMapper.insert(recipient);
        }
        return 0;
    }

    @Override
    public Integer getUnreadCount() {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return 0;
        }
        Integer count = messageRecipientMapper.countUnreadByUserId(currentUserId);
        return count == null ? 0 : count;
    }

    private List<String> getAllowedMessageTypes(Long userId) {
        if (userId == null) {
            return List.of();
        }
        String normalizedRole = normalizeSystemRole(userMapper.getSystemRoleNameByUserId(userId));
        if ("member secretary".equals(normalizedRole)) {
            return List.of(MESSAGE_TYPE_GENERAL);
        }
        if ("schedule assistant".equals(normalizedRole)) {
            return List.of(MESSAGE_TYPE_FIXTURE);
        }
        if ("coach".equals(normalizedRole) && isHeadCoach(userId)) {
            return List.of(MESSAGE_TYPE_TRAINING);
        }
        return List.of();
    }

    private List<Long> normalizeRecipientIds(List<String> recipientIds, Long currentUserId) {
        if (recipientIds == null) {
            return List.of();
        }
        return recipientIds.stream()
                .map(this::parseLongId)
                .filter(Objects::nonNull)
                .filter(id -> !id.equals(currentUserId))
                .distinct()
                .toList();
    }

    private List<MessageRecipientOptionVO> getRecipientOptionsForType(Long currentUserId, String messageType, Long targetId) {
        if (MESSAGE_TYPE_TRAINING.equals(messageType)) {
            if (targetId == null) {
                return List.of();
            }
            Training training = trainingMapper.selectById(targetId);
            if (training == null || !currentUserId.equals(training.getCoachUserId())) {
                return List.of();
            }
            return messageMapper.selectTrainingRecipients(targetId);
        }
        if (MESSAGE_TYPE_FIXTURE.equals(messageType)) {
            if (targetId == null) {
                return List.of();
            }
            Fixture fixture = fixtureMapper.selectById(targetId);
            if (fixture == null) {
                return List.of();
            }
            return messageMapper.selectFixtureRecipients(targetId);
        }
        return messageMapper.selectRecipientOptions().stream()
                .filter(option -> option.getUserId() != null && !option.getUserId().equals(currentUserId))
                .toList();
    }

    private boolean isHeadCoach(Long userId) {
        Integer count = teamCoachMapper.countHeadCoachAssignments(userId);
        return count != null && count > 0;
    }

    private String normalizeSystemRole(String roleName) {
        String normalized = roleName == null ? "" : roleName.trim().toLowerCase();
        if ("membership secretary".equals(normalized) || "member secretary".equals(normalized) || "admin".equals(normalized)) {
            return "member secretary";
        }
        if ("schedule assistant".equals(normalized) || "fixture secretary".equals(normalized)) {
            return "schedule assistant";
        }
        if ("coach".equals(normalized)) {
            return "coach";
        }
        return normalized;
    }

    private String normalizeMessageType(String value) {
        if (value == null) {
            return MESSAGE_TYPE_GENERAL;
        }
        String normalized = value.trim().toUpperCase();
        return ALLOWED_MESSAGE_TYPES.contains(normalized) ? normalized : MESSAGE_TYPE_GENERAL;
    }

    private Long parseLongId(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
