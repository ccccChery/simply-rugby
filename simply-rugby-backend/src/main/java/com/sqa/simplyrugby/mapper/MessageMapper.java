package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.Message;
import com.sqa.simplyrugby.vo.MessageDetailVO;
import com.sqa.simplyrugby.vo.MessageInboxVO;
import com.sqa.simplyrugby.vo.MessageRecipientOptionVO;
import com.sqa.simplyrugby.vo.MessageTargetOptionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    @Select("""
            SELECT mr.id AS recipientId,
                   m.id AS messageId,
                   m.message_type AS messageType,
                   m.title,
                   CASE
                     WHEN CHAR_LENGTH(m.content) > 120 THEN CONCAT(SUBSTRING(m.content, 1, 120), '...')
                     ELSE m.content
                   END AS preview,
                   sender.nick_name AS senderName,
                   (
                     SELECT r.view_name
                     FROM users_roles ur
                     INNER JOIN roles r ON r.id = ur.roles_id
                     WHERE ur.users_id = sender.id
                     LIMIT 1
                   ) AS senderSystemRole,
                   DATE_FORMAT(m.created_time, '%Y-%m-%d %H:%i') AS createdTime,
                   CASE WHEN mr.read_status = 'READ' THEN TRUE ELSE FALSE END AS `read`
            FROM message_recipients mr
            INNER JOIN messages m ON m.id = mr.message_id
            INNER JOIN users sender ON sender.id = m.sender_user_id
            WHERE mr.recipient_user_id = #{userId}
            ORDER BY CASE WHEN mr.read_status = 'UNREAD' THEN 0 ELSE 1 END ASC, m.created_time DESC
            """)
    List<MessageInboxVO> selectInboxByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT mr.id AS recipientId,
                   m.id AS messageId,
                   m.message_type AS messageType,
                   m.title,
                   m.content,
                   sender.nick_name AS senderName,
                   (
                     SELECT r.view_name
                     FROM users_roles ur
                     INNER JOIN roles r ON r.id = ur.roles_id
                     WHERE ur.users_id = sender.id
                     LIMIT 1
                   ) AS senderSystemRole,
                   DATE_FORMAT(m.created_time, '%Y-%m-%d %H:%i') AS createdTime,
                   CASE WHEN mr.read_status = 'READ' THEN TRUE ELSE FALSE END AS `read`
            FROM message_recipients mr
            INNER JOIN messages m ON m.id = mr.message_id
            INNER JOIN users sender ON sender.id = m.sender_user_id
            WHERE mr.id = #{recipientId}
              AND mr.recipient_user_id = #{userId}
            LIMIT 1
            """)
    MessageDetailVO selectDetailByRecipientId(@Param("recipientId") Long recipientId, @Param("userId") Long userId);

    @Select("""
            SELECT u.id AS userId,
                   u.nick_name AS nickName,
                   u.email,
                   u.member_category AS memberCategory,
                   COALESCE((
                     SELECT r.view_name
                     FROM users_roles ur
                     INNER JOIN roles r ON r.id = ur.roles_id
                     WHERE ur.users_id = u.id
                     LIMIT 1
                   ), 'member') AS systemRoleName
            FROM users u
            WHERE COALESCE(u.status, 'ACTIVE') = 'ACTIVE'
            ORDER BY u.nick_name ASC
            """)
    List<MessageRecipientOptionVO> selectRecipientOptions();

    @Select("""
            SELECT t.id AS targetId,
                   t.title AS label,
                   CONCAT(team.name, ' | ', DATE_FORMAT(t.training_date, '%Y-%m-%d %H:%i')) AS meta
            FROM trainings t
            INNER JOIN teams team ON team.id = t.team_id
            WHERE t.coach_user_id = #{coachUserId}
              AND t.status = 'SCHEDULED'
            ORDER BY t.training_date ASC
            """)
    List<MessageTargetOptionVO> selectTrainingTargetOptions(@Param("coachUserId") Long coachUserId);

    @Select("""
            SELECT f.id AS targetId,
                   CONCAT(team.name, ' vs ', f.opponent) AS label,
                   CONCAT(DATE_FORMAT(f.match_date, '%Y-%m-%d %H:%i'), ' | ', f.venue) AS meta
            FROM fixtures f
            INNER JOIN teams team ON team.id = f.team_id
            WHERE f.status = 'SCHEDULED'
            ORDER BY f.match_date ASC
            """)
    List<MessageTargetOptionVO> selectFixtureTargetOptions();

    @Select("""
            SELECT DISTINCT u.id AS userId,
                   u.nick_name AS nickName,
                   u.email,
                   u.member_category AS memberCategory,
                   COALESCE((
                     SELECT r.view_name
                     FROM users_roles ur
                     INNER JOIN roles r ON r.id = ur.roles_id
                     WHERE ur.users_id = u.id
                     LIMIT 1
                   ), 'member') AS systemRoleName
            FROM training_attendances ta
            INNER JOIN players p ON p.id = ta.player_id
            INNER JOIN users u ON u.id = p.user_id
            WHERE ta.training_id = #{trainingId}
              AND COALESCE(u.status, 'ACTIVE') = 'ACTIVE'
            ORDER BY u.nick_name ASC
            """)
    List<MessageRecipientOptionVO> selectTrainingRecipients(@Param("trainingId") Long trainingId);

    @Select("""
            SELECT DISTINCT u.id AS userId,
                   u.nick_name AS nickName,
                   u.email,
                   u.member_category AS memberCategory,
                   COALESCE((
                     SELECT r.view_name
                     FROM users_roles ur
                     INNER JOIN roles r ON r.id = ur.roles_id
                     WHERE ur.users_id = u.id
                     LIMIT 1
                   ), 'member') AS systemRoleName
            FROM fixture_squad_members sm
            INNER JOIN players p ON p.id = sm.player_id
            INNER JOIN users u ON u.id = p.user_id
            WHERE sm.fixture_id = #{fixtureId}
              AND COALESCE(u.status, 'ACTIVE') = 'ACTIVE'
            ORDER BY u.nick_name ASC
            """)
    List<MessageRecipientOptionVO> selectFixtureRecipients(@Param("fixtureId") Long fixtureId);
}
