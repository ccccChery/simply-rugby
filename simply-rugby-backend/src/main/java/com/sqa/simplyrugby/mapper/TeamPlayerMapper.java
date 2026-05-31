package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.TeamPlayer;
import com.sqa.simplyrugby.vo.TeamPlayerOptionVO;
import com.sqa.simplyrugby.vo.TeamPlayerVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface TeamPlayerMapper extends BaseMapper<TeamPlayer> {

    @Select("""
            SELECT COUNT(*)
            FROM team_players
            WHERE team_id = #{teamId}
              AND status = 'ACTIVE'
              AND released_at IS NULL
            """)
    Integer countActivePlayersByTeamId(Long teamId);

    @Select("""
            SELECT player_id
            FROM team_players
            WHERE team_id = #{teamId}
              AND status = 'ACTIVE'
              AND released_at IS NULL
            ORDER BY assigned_at ASC, player_id ASC
            """)
    List<Long> selectActivePlayerIdsByTeamId(Long teamId);

    @Select("""
            SELECT team_id
            FROM team_players
            WHERE player_id = #{playerId}
              AND status = 'ACTIVE'
              AND released_at IS NULL
            ORDER BY assigned_at DESC
            LIMIT 1
            """)
    Long selectActiveTeamIdByPlayerId(Long playerId);

    @Update("""
            UPDATE team_players
            SET status = 'RELEASED',
                released_at = CURRENT_TIMESTAMP
            WHERE team_id = #{teamId}
              AND player_id = #{playerId}
              AND status = 'ACTIVE'
              AND released_at IS NULL
            """)
    int releaseActiveAssignment(@Param("teamId") Long teamId, @Param("playerId") Long playerId);

    @Update("""
            UPDATE team_players
            SET status = 'RELEASED',
                released_at = CURRENT_TIMESTAMP
            WHERE team_id = #{teamId}
              AND status = 'ACTIVE'
              AND released_at IS NULL
            """)
    int releaseActiveAssignmentsByTeamId(Long teamId);

    @Delete("""
            DELETE FROM team_players
            WHERE team_id = #{teamId}
            """)
    int deleteByTeamId(Long teamId);

    @Select("""
            SELECT p.id AS playerId,
                   p.user_id AS userId,
                   u.nick_name AS nickName,
                   u.member_category AS memberCategory,
                   p.position,
                   p.squad_group AS squadGroup
            FROM players p
            INNER JOIN users u ON u.id = p.user_id
            LEFT JOIN team_players tp
              ON tp.player_id = p.id
             AND tp.status = 'ACTIVE'
             AND tp.released_at IS NULL
            WHERE u.member_category IN ('Player', 'Junior Player')
              AND COALESCE(u.status, 'ACTIVE') = 'ACTIVE'
              AND (
                    tp.id IS NULL
                    OR (#{teamId} IS NOT NULL AND tp.team_id = #{teamId})
                  )
            ORDER BY u.nick_name ASC
            """)
    List<TeamPlayerOptionVO> selectPlayerOptions(Long teamId);

    @Select("""
            SELECT p.id AS playerId,
                   p.user_id AS userId,
                   u.nick_name AS nickName,
                   u.member_category AS memberCategory,
                   p.position,
                   p.squad_group AS squadGroup
            FROM team_players tp
            INNER JOIN players p ON p.id = tp.player_id
            INNER JOIN users u ON u.id = p.user_id
            WHERE tp.team_id = #{teamId}
              AND tp.status = 'ACTIVE'
              AND tp.released_at IS NULL
              AND u.member_category IN ('Player', 'Junior Player')
              AND COALESCE(u.status, 'ACTIVE') = 'ACTIVE'
            ORDER BY u.nick_name ASC
            """)
    List<TeamPlayerOptionVO> selectTrainingPlayerOptionsByTeamId(Long teamId);

    @Select("""
            SELECT p.id AS playerId,
                   p.user_id AS userId,
                   u.nick_name AS nickName,
                   u.sru_number AS sruNumber,
                   u.member_category AS memberCategory,
                   p.position,
                   p.squad_group AS squadGroup
            FROM team_players tp
            INNER JOIN players p ON p.id = tp.player_id
            INNER JOIN users u ON u.id = p.user_id
            WHERE tp.team_id = #{teamId}
              AND tp.status = 'ACTIVE'
              AND tp.released_at IS NULL
            ORDER BY u.nick_name ASC
            """)
    List<TeamPlayerVO> selectPlayerVOsByTeamId(Long teamId);
}
