package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.HomePlayerCard;
import com.sqa.simplyrugby.vo.HomePlayerCardPlayerOptionVO;
import com.sqa.simplyrugby.vo.HomePlayerCardPublicVO;
import com.sqa.simplyrugby.vo.HomePlayerCardVO;
import com.sqa.simplyrugby.vo.PublicHomeFixtureVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HomePlayerCardMapper extends BaseMapper<HomePlayerCard> {

    @Select("""
            SELECT COUNT(1)
            FROM home_player_cards
            WHERE active = 1
              AND (#{excludeId} IS NULL OR id <> #{excludeId})
            """)
    Integer countActiveCards(@Param("excludeId") Long excludeId);

    @Select("""
            SELECT h.id,
                   h.player_id AS playerId,
                   u.nick_name AS nickName,
                   u.member_category AS memberCategory,
                   COALESCE(p.position, '') AS position,
                   h.tagline,
                   h.sort
            FROM home_player_cards h
            INNER JOIN players p ON p.id = h.player_id
            INNER JOIN users u ON u.id = p.user_id
            ORDER BY h.sort ASC, h.id ASC
            """)
    List<HomePlayerCardVO> selectManageList();

    @Select("""
            SELECT h.player_id AS playerId,
                   u.nick_name AS nickName,
                   u.member_category AS memberCategory,
                   COALESCE(p.position, '') AS position,
                   h.tagline,
                   COALESCE(MAX(CASE WHEN ai.skill_type = 'PASSING' AND ai.skill_item = 'STANDARD' THEN ai.score END), 0) AS passingStandard,
                   COALESCE(MAX(CASE WHEN ai.skill_type = 'PASSING' AND ai.skill_item = 'SPIN' THEN ai.score END), 0) AS passingSpin,
                   COALESCE(MAX(CASE WHEN ai.skill_type = 'PASSING' AND ai.skill_item = 'POP' THEN ai.score END), 0) AS passingPop,
                   COALESCE(MAX(CASE WHEN ai.skill_type = 'TACKLING' AND ai.skill_item = 'FRONT' THEN ai.score END), 0) AS tacklingFront,
                   COALESCE(MAX(CASE WHEN ai.skill_type = 'TACKLING' AND ai.skill_item = 'REAR' THEN ai.score END), 0) AS tacklingRear,
                   COALESCE(MAX(CASE WHEN ai.skill_type = 'TACKLING' AND ai.skill_item = 'SIDE' THEN ai.score END), 0) AS tacklingSide,
                   COALESCE(MAX(CASE WHEN ai.skill_type = 'TACKLING' AND ai.skill_item = 'SCRABBLE' THEN ai.score END), 0) AS tacklingScrabble,
                   COALESCE(MAX(CASE WHEN ai.skill_type = 'KICKING' AND ai.skill_item = 'DROP' THEN ai.score END), 0) AS kickingDrop,
                   COALESCE(MAX(CASE WHEN ai.skill_type = 'KICKING' AND ai.skill_item = 'PUNT' THEN ai.score END), 0) AS kickingPunt,
                   COALESCE(MAX(CASE WHEN ai.skill_type = 'KICKING' AND ai.skill_item = 'GRUBBER' THEN ai.score END), 0) AS kickingGrubber,
                   COALESCE(MAX(CASE WHEN ai.skill_type = 'KICKING' AND ai.skill_item = 'GOAL' THEN ai.score END), 0) AS kickingGoal
            FROM home_player_cards h
            INNER JOIN players p ON p.id = h.player_id
            INNER JOIN users u ON u.id = p.user_id
            LEFT JOIN assessment_sessions s ON s.id = (
                SELECT s2.id
                FROM assessment_sessions s2
                WHERE s2.player_id = h.player_id
                ORDER BY s2.assessment_date DESC, s2.id DESC
                LIMIT 1
            )
            LEFT JOIN assessment_items ai ON ai.session_id = s.id
            GROUP BY h.player_id, u.nick_name, u.member_category, p.position, h.tagline, h.sort, h.id
            ORDER BY h.sort ASC, h.id ASC
            LIMIT #{limit}
            """)
    List<HomePlayerCardPublicVO> selectPublicCards(@Param("limit") Integer limit);

    @Select("""
            SELECT p.id AS playerId,
                   u.nick_name AS nickName,
                   u.member_category AS memberCategory,
                   COALESCE(p.position, '') AS position
            FROM players p
            INNER JOIN users u ON u.id = p.user_id
            WHERE u.member_category IN ('Player', 'Junior Player')
            ORDER BY u.nick_name ASC
            """)
    List<HomePlayerCardPlayerOptionVO> selectPlayerOptions();

    @Select("""
            SELECT f.id AS fixtureId,
                   t.name AS teamName,
                   f.opponent,
                   DATE_FORMAT(f.match_date, '%Y-%m-%d %H:%i') AS matchDate,
                   f.venue,
                   f.home_away AS homeAway
            FROM fixtures f
            INNER JOIN teams t ON t.id = f.team_id
            WHERE f.status = 'SCHEDULED'
            ORDER BY f.match_date ASC
            LIMIT #{limit}
            """)
    List<PublicHomeFixtureVO> selectUpcomingFixtures(@Param("limit") Integer limit);
}
