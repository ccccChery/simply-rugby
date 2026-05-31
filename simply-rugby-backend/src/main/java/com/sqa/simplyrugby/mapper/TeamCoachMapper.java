package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.TeamCoach;
import com.sqa.simplyrugby.vo.TeamCoachVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TeamCoachMapper extends BaseMapper<TeamCoach> {

    @Delete("DELETE FROM team_coaches WHERE team_id = #{teamId}")
    int deleteByTeamId(Long teamId);

    @Select("""
            SELECT tc.coach_user_id AS coachUserId,
                   u.nick_name AS coachName,
                   u.email AS coachEmail,
                   tc.coach_role AS coachRole
            FROM team_coaches tc
            INNER JOIN users u ON u.id = tc.coach_user_id
            WHERE tc.team_id = #{teamId}
            ORDER BY CASE WHEN tc.coach_role = 'HEAD_COACH' THEN 0 ELSE 1 END, u.nick_name ASC
            """)
    List<TeamCoachVO> selectCoachesByTeamId(Long teamId);

    @Select("SELECT COUNT(*) FROM team_coaches WHERE team_id = #{teamId} AND coach_user_id = #{coachUserId} AND coach_role = 'HEAD_COACH'")
    Integer countHeadCoachAssignment(Long teamId, Long coachUserId);

    @Select("SELECT COUNT(*) FROM team_coaches WHERE coach_user_id = #{coachUserId} AND coach_role = 'HEAD_COACH'")
    Integer countHeadCoachAssignments(Long coachUserId);

    @Select("SELECT COUNT(*) FROM team_coaches WHERE team_id = #{teamId} AND coach_user_id = #{coachUserId}")
    Integer countCoachAssignment(Long teamId, Long coachUserId);

    @Select("""
            SELECT COUNT(*)
            FROM team_coaches
            WHERE coach_user_id = #{coachUserId}
              AND team_id <> #{excludedTeamId}
            """)
    Integer countOtherTeamAssignments(@Param("coachUserId") Long coachUserId, @Param("excludedTeamId") Long excludedTeamId);
}
