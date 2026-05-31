package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.Team;
import com.sqa.simplyrugby.vo.TeamCardVO;
import com.sqa.simplyrugby.vo.TeamCoachOptionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TeamMapper extends BaseMapper<Team> {

    @Select("""
            SELECT t.id,
                   t.name,
                   s.name AS sectionName,
                   s.section_type AS sectionType,
                   t.age_group AS ageGroup,
                   t.description,
                   t.status,
                   (
                     SELECT u.nick_name
                     FROM team_coaches tc
                     INNER JOIN users u ON u.id = tc.coach_user_id
                     WHERE tc.team_id = t.id AND tc.coach_role = 'HEAD_COACH'
                     LIMIT 1
                   ) AS headCoachName,
                   (
                     SELECT COUNT(*)
                     FROM team_coaches tc
                     WHERE tc.team_id = t.id
                   ) AS coachCount,
                   (
                     SELECT COUNT(*)
                     FROM team_players tp
                     INNER JOIN players p ON p.id = tp.player_id
                     INNER JOIN users u ON u.id = p.user_id
                     WHERE tp.team_id = t.id
                       AND tp.status = 'ACTIVE'
                       AND tp.released_at IS NULL
                       AND u.member_category IN ('Player', 'Junior Player')
                   ) AS playerCount
            FROM teams t
            LEFT JOIN sections s ON s.id = t.section_id
            ORDER BY t.name ASC
            """)
    List<TeamCardVO> selectTeamCards();

    @Select("""
            SELECT DISTINCT t.id,
                   t.name,
                   s.name AS sectionName,
                   s.section_type AS sectionType,
                   t.age_group AS ageGroup,
                   t.description,
                   t.status,
                   (
                     SELECT u.nick_name
                     FROM team_coaches tc2
                     INNER JOIN users u ON u.id = tc2.coach_user_id
                     WHERE tc2.team_id = t.id AND tc2.coach_role = 'HEAD_COACH'
                     LIMIT 1
                   ) AS headCoachName,
                   (
                     SELECT COUNT(*)
                     FROM team_coaches tc3
                     WHERE tc3.team_id = t.id
                   ) AS coachCount,
                   (
                     SELECT COUNT(*)
                     FROM team_players tp
                     INNER JOIN players p ON p.id = tp.player_id
                     INNER JOIN users u ON u.id = p.user_id
                     WHERE tp.team_id = t.id
                       AND tp.status = 'ACTIVE'
                       AND tp.released_at IS NULL
                       AND u.member_category IN ('Player', 'Junior Player')
                   ) AS playerCount
            FROM teams t
            LEFT JOIN sections s ON s.id = t.section_id
            INNER JOIN team_coaches tc ON tc.team_id = t.id
            WHERE tc.coach_user_id = #{coachUserId}
            ORDER BY t.name ASC
            """)
    List<TeamCardVO> selectTeamCardsByCoachUserId(Long coachUserId);

    @Select("""
            SELECT DISTINCT t.id,
                   t.name,
                   s.name AS sectionName,
                   s.section_type AS sectionType,
                   t.age_group AS ageGroup,
                   t.description,
                   t.status,
                   (
                     SELECT u.nick_name
                     FROM team_coaches tc2
                     INNER JOIN users u ON u.id = tc2.coach_user_id
                     WHERE tc2.team_id = t.id AND tc2.coach_role = 'HEAD_COACH'
                     LIMIT 1
                   ) AS headCoachName,
                   (
                     SELECT COUNT(*)
                     FROM team_coaches tc3
                     WHERE tc3.team_id = t.id
                   ) AS coachCount,
                   (
                     SELECT COUNT(*)
                     FROM team_players tp
                     INNER JOIN players p ON p.id = tp.player_id
                     INNER JOIN users u ON u.id = p.user_id
                     WHERE tp.team_id = t.id
                       AND tp.status = 'ACTIVE'
                       AND tp.released_at IS NULL
                       AND u.member_category IN ('Player', 'Junior Player')
                   ) AS playerCount
            FROM teams t
            LEFT JOIN sections s ON s.id = t.section_id
            INNER JOIN team_coaches tc ON tc.team_id = t.id
            WHERE tc.coach_user_id = #{coachUserId}
              AND tc.coach_role = 'HEAD_COACH'
            ORDER BY t.name ASC
            """)
    List<TeamCardVO> selectTeamCardsByHeadCoachUserId(Long coachUserId);

    @Select("""
            SELECT u.id AS userId,
                   u.nick_name AS nickName,
                   u.email,
                   tc.team_id AS assignedTeamId,
                   t.name AS assignedTeamName
            FROM users u
            INNER JOIN users_roles ur ON ur.users_id = u.id
            INNER JOIN roles r ON r.id = ur.roles_id
            LEFT JOIN team_coaches tc ON tc.coach_user_id = u.id
            LEFT JOIN teams t ON t.id = tc.team_id
            WHERE LOWER(r.view_name) = 'coach'
              AND u.member_category = 'Non-player'
              AND COALESCE(u.status, 'ACTIVE') = 'ACTIVE'
              AND (tc.team_id IS NULL OR tc.team_id = #{teamId})
            ORDER BY u.nick_name ASC
            """)
    List<TeamCoachOptionVO> selectCoachOptions(Long teamId);

}
