package com.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.entity.AssessmentItem;
import com.sqa.simplyrugby.entity.AssessmentSession;
import com.sqa.simplyrugby.entity.Player;
import com.sqa.simplyrugby.entity.PlayerSkillAssessment;
import com.sqa.simplyrugby.entity.User;
import com.sqa.simplyrugby.mapper.AssessmentItemMapper;
import com.sqa.simplyrugby.mapper.AssessmentSessionMapper;
import com.sqa.simplyrugby.mapper.PlayerMapper;
import com.sqa.simplyrugby.mapper.UserMapper;
import com.sqa.simplyrugby.service.PlayerSkillAssessmentService;
import com.sqa.simplyrugby.vo.PlayerSkillAssessmentVO;
import com.sqa.simplyrugby.vo.SkillRadarVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PlayerSkillAssessmentServiceImpl implements PlayerSkillAssessmentService {
    private static final String TYPE_PASSING = "PASSING";
    private static final String TYPE_TACKLING = "TACKLING";
    private static final String TYPE_KICKING = "KICKING";

    private static final String ITEM_STANDARD = "STANDARD";
    private static final String ITEM_SPIN = "SPIN";
    private static final String ITEM_POP = "POP";
    private static final String ITEM_FRONT = "FRONT";
    private static final String ITEM_REAR = "REAR";
    private static final String ITEM_SIDE = "SIDE";
    private static final String ITEM_SCRABBLE = "SCRABBLE";
    private static final String ITEM_DROP = "DROP";
    private static final String ITEM_PUNT = "PUNT";
    private static final String ITEM_GRUBBER = "GRUBBER";
    private static final String ITEM_GOAL = "GOAL";

    @Resource
    private PlayerMapper playerMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private AssessmentSessionMapper assessmentSessionMapper;

    @Resource
    private AssessmentItemMapper assessmentItemMapper;

    @Override
    public SkillRadarVO getLatestRadarDataByPlayerId(Long playerId) {
        SkillRadarVO vo = new SkillRadarVO();
        vo.setPlayerId(playerId);

        AssessmentSession latestSession = getLatestAssessmentSession(playerId);
        if (latestSession == null) {
            vo.setAssessmentDate("No Data");
            vo.setPassingScores(Arrays.asList(0, 0, 0));
            vo.setTacklingScores(Arrays.asList(0, 0, 0, 0));
            vo.setKickingScores(Arrays.asList(0, 0, 0, 0));
            return vo;
        }

        Map<String, AssessmentItem> itemMap = getAssessmentItemMap(latestSession.getId());
        vo.setAssessmentDate(latestSession.getAssessmentDate() == null ? "No Data" : latestSession.getAssessmentDate().toString());
        vo.setPassingScores(Arrays.asList(
                getScore(itemMap, TYPE_PASSING, ITEM_STANDARD),
                getScore(itemMap, TYPE_PASSING, ITEM_SPIN),
                getScore(itemMap, TYPE_PASSING, ITEM_POP)
        ));
        vo.setTacklingScores(Arrays.asList(
                getScore(itemMap, TYPE_TACKLING, ITEM_FRONT),
                getScore(itemMap, TYPE_TACKLING, ITEM_REAR),
                getScore(itemMap, TYPE_TACKLING, ITEM_SIDE),
                getScore(itemMap, TYPE_TACKLING, ITEM_SCRABBLE)
        ));
        vo.setKickingScores(Arrays.asList(
                getScore(itemMap, TYPE_KICKING, ITEM_DROP),
                getScore(itemMap, TYPE_KICKING, ITEM_PUNT),
                getScore(itemMap, TYPE_KICKING, ITEM_GRUBBER),
                getScore(itemMap, TYPE_KICKING, ITEM_GOAL)
        ));
        return vo;
    }

    @Override
    public PlayerSkillAssessmentVO getLatestAssessmentByPlayerId(Long playerId) {
        if (!canViewAssessment(playerId)) {
            return null;
        }
        AssessmentSession latestSession = getLatestAssessmentSession(playerId);
        if (latestSession == null) {
            return null;
        }
        return toVO(latestSession, getAssessmentItemMap(latestSession.getId()));
    }

    @Override
    public List<PlayerSkillAssessmentVO> getAssessmentHistoryByPlayerId(Long playerId) {
        if (!canViewAssessment(playerId)) {
            return List.of();
        }
        List<AssessmentSession> sessions = assessmentSessionMapper.selectList(
                new LambdaQueryWrapper<AssessmentSession>()
                        .eq(AssessmentSession::getPlayerId, playerId)
                        .orderByDesc(AssessmentSession::getAssessmentDate)
                        .orderByDesc(AssessmentSession::getId)
        );
        return sessions.stream()
                .map(session -> toVO(session, getAssessmentItemMap(session.getId())))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean saveAssessment(PlayerSkillAssessment assessment) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (!isCoach(currentUserId) || assessment == null || assessment.getPlayerId() == null) {
            return false;
        }

        Player player = playerMapper.selectById(assessment.getPlayerId());
        if (player == null) {
            return false;
        }

        if (assessment.getAssessmentDate() == null) {
            assessment.setAssessmentDate(LocalDate.now());
        }

        if (assessment.getId() != null) {
            AssessmentSession existingSession = assessmentSessionMapper.selectById(assessment.getId());
            if (existingSession == null || !currentUserId.equals(existingSession.getAssessedBy())) {
                return false;
            }
            updateAssessmentSession(existingSession, assessment, currentUserId);
            return true;
        }

        createAssessmentSession(assessment, currentUserId);
        return true;
    }

    private AssessmentSession getLatestAssessmentSession(Long playerId) {
        return assessmentSessionMapper.selectOne(
                new LambdaQueryWrapper<AssessmentSession>()
                        .eq(AssessmentSession::getPlayerId, playerId)
                        .orderByDesc(AssessmentSession::getAssessmentDate)
                        .orderByDesc(AssessmentSession::getId)
                        .last("LIMIT 1")
        );
    }

    private boolean canViewAssessment(Long playerId) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return false;
        }
        Player player = playerMapper.selectById(playerId);
        if (player == null) {
            return false;
        }
        return currentUserId.equals(player.getUserId()) || isCoach(currentUserId) || isMembershipSecretary(currentUserId);
    }

    private boolean isCoach(Long userId) {
        if (userId == null) {
            return false;
        }
        String systemRoleName = userMapper.getSystemRoleNameByUserId(userId);
        return systemRoleName != null && "coach".equalsIgnoreCase(systemRoleName.trim());
    }

    private boolean isMembershipSecretary(Long userId) {
        if (userId == null) {
            return false;
        }
        String systemRoleName = userMapper.getSystemRoleNameByUserId(userId);
        return systemRoleName != null && "membership secretary".equalsIgnoreCase(systemRoleName.trim());
    }

    private PlayerSkillAssessmentVO toVO(AssessmentSession session, Map<String, AssessmentItem> itemMap) {
        PlayerSkillAssessmentVO vo = new PlayerSkillAssessmentVO();
        vo.setId(session.getId());
        vo.setPlayerId(session.getPlayerId());
        vo.setCoachId(session.getAssessedBy());
        vo.setCoachName(resolveCoachName(session.getAssessedBy()));
        vo.setAssessmentDate(session.getAssessmentDate() == null ? null : session.getAssessmentDate().toString());
        vo.setPassingStandard(getScore(itemMap, TYPE_PASSING, ITEM_STANDARD));
        vo.setPassingSpin(getScore(itemMap, TYPE_PASSING, ITEM_SPIN));
        vo.setPassingPop(getScore(itemMap, TYPE_PASSING, ITEM_POP));
        vo.setPassingComments(getTypeComments(itemMap, TYPE_PASSING));
        vo.setTacklingFront(getScore(itemMap, TYPE_TACKLING, ITEM_FRONT));
        vo.setTacklingRear(getScore(itemMap, TYPE_TACKLING, ITEM_REAR));
        vo.setTacklingSide(getScore(itemMap, TYPE_TACKLING, ITEM_SIDE));
        vo.setTacklingScrabble(getScore(itemMap, TYPE_TACKLING, ITEM_SCRABBLE));
        vo.setTacklingComments(getTypeComments(itemMap, TYPE_TACKLING));
        vo.setKickingDrop(getScore(itemMap, TYPE_KICKING, ITEM_DROP));
        vo.setKickingPunt(getScore(itemMap, TYPE_KICKING, ITEM_PUNT));
        vo.setKickingGrubber(getScore(itemMap, TYPE_KICKING, ITEM_GRUBBER));
        vo.setKickingGoal(getScore(itemMap, TYPE_KICKING, ITEM_GOAL));
        vo.setKickingComments(getTypeComments(itemMap, TYPE_KICKING));
        vo.setComments(session.getOverallComments());
        vo.setOverallScore(calculateOverallScore(vo));
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        vo.setEditable(currentUserId != null && currentUserId.equals(session.getAssessedBy()));
        return vo;
    }

    private String resolveCoachName(Long coachId) {
        if (coachId == null) {
            return "Unknown Coach";
        }
        User coach = userMapper.selectById(coachId);
        if (coach == null || coach.getNickName() == null || coach.getNickName().trim().isEmpty()) {
            return "Unknown Coach";
        }
        return coach.getNickName();
    }

    private Double calculateOverallScore(PlayerSkillAssessmentVO vo) {
        int total = vo.getPassingStandard() + vo.getPassingSpin() + vo.getPassingPop()
                + vo.getTacklingFront() + vo.getTacklingRear() + vo.getTacklingSide() + vo.getTacklingScrabble()
                + vo.getKickingDrop() + vo.getKickingPunt() + vo.getKickingGrubber() + vo.getKickingGoal();
        return Math.round((total / 11.0) * 10.0) / 10.0;
    }

    private Map<String, AssessmentItem> getAssessmentItemMap(Long sessionId) {
        return assessmentItemMapper.selectList(
                        new LambdaQueryWrapper<AssessmentItem>()
                                .eq(AssessmentItem::getSessionId, sessionId)
                ).stream()
                .collect(Collectors.toMap(
                        item -> item.getSkillType() + ":" + item.getSkillItem(),
                        Function.identity(),
                        (first, second) -> first
                ));
    }

    private Integer getScore(Map<String, AssessmentItem> itemMap, String type, String item) {
        AssessmentItem assessmentItem = itemMap.get(type + ":" + item);
        return assessmentItem == null || assessmentItem.getScore() == null ? 0 : assessmentItem.getScore();
    }

    private String getTypeComments(Map<String, AssessmentItem> itemMap, String type) {
        return itemMap.values().stream()
                .filter(item -> type.equals(item.getSkillType()))
                .map(AssessmentItem::getComments)
                .filter(comment -> comment != null && !comment.trim().isEmpty())
                .findFirst()
                .orElse(null);
    }

    private void updateAssessmentSession(AssessmentSession session, PlayerSkillAssessment source, Long currentUserId) {
        session.setPlayerId(source.getPlayerId());
        session.setAssessedBy(currentUserId);
        session.setAssessmentDate(source.getAssessmentDate());
        session.setOverallComments(source.getComments());
        assessmentSessionMapper.updateById(session);
        syncAssessmentItems(session.getId(), source);
    }

    private void createAssessmentSession(PlayerSkillAssessment source, Long currentUserId) {
        AssessmentSession session = new AssessmentSession();
        session.setPlayerId(source.getPlayerId());
        session.setAssessedBy(currentUserId);
        session.setAssessmentDate(source.getAssessmentDate());
        session.setOverallComments(source.getComments());
        assessmentSessionMapper.insert(session);
        syncAssessmentItems(session.getId(), source);
    }

    private void syncAssessmentItems(Long sessionId, PlayerSkillAssessment source) {
        saveOrUpdateAssessmentItem(sessionId, TYPE_PASSING, ITEM_STANDARD, source.getPassingStandard(), source.getPassingComments());
        saveOrUpdateAssessmentItem(sessionId, TYPE_PASSING, ITEM_SPIN, source.getPassingSpin(), source.getPassingComments());
        saveOrUpdateAssessmentItem(sessionId, TYPE_PASSING, ITEM_POP, source.getPassingPop(), source.getPassingComments());
        saveOrUpdateAssessmentItem(sessionId, TYPE_TACKLING, ITEM_FRONT, source.getTacklingFront(), source.getTacklingComments());
        saveOrUpdateAssessmentItem(sessionId, TYPE_TACKLING, ITEM_REAR, source.getTacklingRear(), source.getTacklingComments());
        saveOrUpdateAssessmentItem(sessionId, TYPE_TACKLING, ITEM_SIDE, source.getTacklingSide(), source.getTacklingComments());
        saveOrUpdateAssessmentItem(sessionId, TYPE_TACKLING, ITEM_SCRABBLE, source.getTacklingScrabble(), source.getTacklingComments());
        saveOrUpdateAssessmentItem(sessionId, TYPE_KICKING, ITEM_DROP, source.getKickingDrop(), source.getKickingComments());
        saveOrUpdateAssessmentItem(sessionId, TYPE_KICKING, ITEM_PUNT, source.getKickingPunt(), source.getKickingComments());
        saveOrUpdateAssessmentItem(sessionId, TYPE_KICKING, ITEM_GRUBBER, source.getKickingGrubber(), source.getKickingComments());
        saveOrUpdateAssessmentItem(sessionId, TYPE_KICKING, ITEM_GOAL, source.getKickingGoal(), source.getKickingComments());
    }

    private void saveOrUpdateAssessmentItem(Long sessionId, String skillType, String skillItem, Integer score, String comments) {
        AssessmentItem existing = assessmentItemMapper.selectOne(
                new LambdaQueryWrapper<AssessmentItem>()
                        .eq(AssessmentItem::getSessionId, sessionId)
                        .eq(AssessmentItem::getSkillType, skillType)
                        .eq(AssessmentItem::getSkillItem, skillItem)
                        .last("LIMIT 1")
        );
        if (existing == null) {
            AssessmentItem item = new AssessmentItem();
            item.setSessionId(sessionId);
            item.setSkillType(skillType);
            item.setSkillItem(skillItem);
            item.setScore(score);
            item.setComments(comments);
            assessmentItemMapper.insert(item);
            return;
        }
        existing.setScore(score);
        existing.setComments(comments);
        assessmentItemMapper.updateById(existing);
    }
}
