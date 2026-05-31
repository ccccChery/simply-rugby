package com.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.dto.TeamCoachMemberDTO;
import com.sqa.simplyrugby.entity.Fixture;
import com.sqa.simplyrugby.entity.FixtureSquadMember;
import com.sqa.simplyrugby.entity.MatchPlayerPerformance;
import com.sqa.simplyrugby.dto.TeamSaveDTO;
import com.sqa.simplyrugby.entity.Player;
import com.sqa.simplyrugby.entity.Section;
import com.sqa.simplyrugby.entity.Team;
import com.sqa.simplyrugby.entity.TeamCoach;
import com.sqa.simplyrugby.entity.TeamPlayer;
import com.sqa.simplyrugby.entity.User;
import com.sqa.simplyrugby.mapper.PlayerMapper;
import com.sqa.simplyrugby.mapper.RoleMapper;
import com.sqa.simplyrugby.mapper.SectionMapper;
import com.sqa.simplyrugby.mapper.TeamCoachMapper;
import com.sqa.simplyrugby.mapper.TeamMapper;
import com.sqa.simplyrugby.mapper.TeamPlayerMapper;
import com.sqa.simplyrugby.mapper.FixtureMapper;
import com.sqa.simplyrugby.mapper.FixtureSquadMemberMapper;
import com.sqa.simplyrugby.mapper.MatchPlayerPerformanceMapper;
import com.sqa.simplyrugby.mapper.TrainingMapper;
import com.sqa.simplyrugby.mapper.UserMapper;
import com.sqa.simplyrugby.service.TeamService;
import com.sqa.simplyrugby.vo.TeamCardVO;
import com.sqa.simplyrugby.vo.TeamCoachOptionVO;
import com.sqa.simplyrugby.vo.TeamDetailVO;
import com.sqa.simplyrugby.vo.TeamPlayerOptionVO;
import com.sqa.simplyrugby.vo.TeamPlayerVO;
import com.sqa.simplyrugby.vo.TeamSectionOptionVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class TeamServiceImpl extends ServiceImpl<TeamMapper, Team> implements TeamService {
    private static final String TEAM_STATUS_ACTIVE = "ACTIVE";
    private static final String HEAD_COACH = "HEAD_COACH";
    private static final String ASSISTANT_COACH = "ASSISTANT_COACH";
    private static final String SECTION_SENIOR = "SENIOR";
    private static final String SECTION_JUNIOR = "JUNIOR";

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private TeamMapper teamMapper;

    @Resource
    private SectionMapper sectionMapper;

    @Resource
    private TeamCoachMapper teamCoachMapper;

    @Resource
    private PlayerMapper playerMapper;

    @Resource
    private TeamPlayerMapper teamPlayerMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private FixtureMapper fixtureMapper;

    @Resource
    private TrainingMapper trainingMapper;

    @Resource
    private FixtureSquadMemberMapper fixtureSquadMemberMapper;

    @Resource
    private MatchPlayerPerformanceMapper matchPlayerPerformanceMapper;

    @Override
    public List<TeamCardVO> getVisibleTeams() {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        List<TeamCardVO> teams = teamMapper.selectTeamCards();
        for (TeamCardVO team : teams) {
            applyTeamPermissions(team, currentUserId);
        }
        return teams;
    }

    @Override
    public TeamDetailVO getTeamDetail(Long id) {
        if (id == null) {
            return null;
        }
        Team team = this.getById(id);
        if (team == null || !canViewTeam(id)) {
            return null;
        }

        TeamDetailVO vo = new TeamDetailVO();
        vo.setId(team.getId());
        vo.setName(team.getName());
        vo.setSectionId(team.getSectionId());
        vo.setAgeGroup(team.getAgeGroup());
        vo.setDescription(team.getDescription());
        vo.setStatus(normalizeTeamStatus(team.getStatus()));
        Section section = team.getSectionId() == null ? null : sectionMapper.selectById(team.getSectionId());
        if (section != null) {
            vo.setSectionName(section.getName());
            vo.setSectionType(section.getSectionType());
        }
        applyTeamPermissions(vo, BaseContext.getUserIdThreadLocal(), id);
        vo.setCoaches(teamCoachMapper.selectCoachesByTeamId(id));
        vo.setPlayers(selectPlayersByTeamId(id));
        return vo;
    }

    @Override
    public List<TeamCoachOptionVO> getCoachOptions(Long teamId) {
        if (!canManageCoaches(null, BaseContext.getUserIdThreadLocal())) {
            return new ArrayList<>();
        }
        return teamMapper.selectCoachOptions(teamId);
    }

    @Override
    public List<TeamSectionOptionVO> getSectionOptions() {
        return sectionMapper.selectSectionOptions();
    }

    @Override
    public List<TeamPlayerOptionVO> getPlayerOptions(Long teamId) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null || (!isAdmin(currentUserId) && !isCoach(currentUserId))) {
            return new ArrayList<>();
        }
        return teamPlayerMapper.selectPlayerOptions(teamId);
    }

    @Override
    @Transactional
    public Integer saveTeam(TeamSaveDTO dto) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        boolean isCreate = dto == null || dto.getId() == null;
        if (isCreate && !isAdmin(currentUserId)) {
            return 7;
        }
        if (dto == null || dto.getName() == null || dto.getName().trim().isEmpty()) {
            return 1;
        }
        if (dto.getSectionId() == null) {
            return 11;
        }
        Section section = sectionMapper.selectById(dto.getSectionId());
        if (section == null) {
            return 11;
        }
        String teamName = dto.getName().trim();
        Team existingByName = this.lambdaQuery()
                .eq(Team::getName, teamName)
                .one();
        if (existingByName != null && (dto.getId() == null || !existingByName.getId().equals(dto.getId()))) {
            return 9;
        }
        Team team = dto.getId() == null ? new Team() : this.getById(dto.getId());
        if (dto.getId() != null && team == null) {
            return 8;
        }
        List<Long> playerIds = dto.getPlayerIds() == null ? new ArrayList<>() : dto.getPlayerIds().stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        for (Long playerId : playerIds) {
            Player player = playerMapper.selectById(playerId);
            if (player == null || !isTeamEligiblePlayer(player.getUserId())) {
                return 6;
            }
            Long existingTeamId = teamPlayerMapper.selectActiveTeamIdByPlayerId(playerId);
            if (existingTeamId != null && (team == null || team.getId() == null || !existingTeamId.equals(team.getId()))) {
                return 13;
            }
            if (!isPlayerAllowedForSection(player.getUserId(), section.getSectionType())) {
                return 12;
            }
        }

        boolean canEdit = isAdmin(currentUserId) || (dto.getId() != null && isHeadCoachOfTeam(dto.getId(), currentUserId));
        if (!canEdit) {
            return 7;
        }
        if (team == null) {
            team = new Team();
        }

        List<TeamCoachMemberDTO> coaches = dto.getCoaches() == null ? List.of() : dto.getCoaches();
        boolean canManageCoaches = isAdmin(currentUserId);
        if (canManageCoaches) {
            if (coaches.size() < 3) {
                return 2;
            }

            long headCoachCount = coaches.stream()
                    .filter(c -> HEAD_COACH.equalsIgnoreCase(normalizeCoachRole(c == null ? null : c.getCoachRole())))
                    .count();
            if (headCoachCount != 1) {
                return 3;
            }

            Set<Long> coachIds = new HashSet<>();
            for (TeamCoachMemberDTO coach : coaches) {
                if (coach == null || coach.getCoachUserId() == null || !coachIds.add(coach.getCoachUserId())) {
                    return 4;
                }
                if (!isEligibleCoach(coach.getCoachUserId())) {
                    return 5;
                }
                Long excludedTeamId = team == null || team.getId() == null ? -1L : team.getId();
                Integer otherAssignments = teamCoachMapper.countOtherTeamAssignments(coach.getCoachUserId(), excludedTeamId);
                if (otherAssignments != null && otherAssignments > 0) {
                    return 10;
                }
            }
        }

        team.setName(teamName);
        team.setSectionId(dto.getSectionId());
        team.setAgeGroup(dto.getAgeGroup());
        team.setDescription(dto.getDescription());
        team.setStatus(normalizeTeamStatus(dto.getStatus()));

        if (team.getId() == null) {
            this.save(team);
        } else {
            this.updateById(team);
        }

        Long teamId = team.getId();
        if (canManageCoaches) {
            teamCoachMapper.deleteByTeamId(teamId);
            for (TeamCoachMemberDTO coach : coaches) {
                TeamCoach teamCoach = new TeamCoach();
                teamCoach.setTeamId(teamId);
                teamCoach.setCoachUserId(coach.getCoachUserId());
                teamCoach.setCoachRole(normalizeCoachRole(coach.getCoachRole()));
                teamCoachMapper.insert(teamCoach);
            }
        }

        syncPlayerAssignments(teamId, playerIds);

        return 0;
    }

    private void syncPlayerAssignments(Long teamId, List<Long> playerIds) {
        List<Long> currentAssignments = teamPlayerMapper.selectActivePlayerIdsByTeamId(teamId);
        Set<Long> currentSet = new HashSet<>(currentAssignments);
        Set<Long> targetSet = new HashSet<>(playerIds);

        for (Long currentPlayerId : currentSet) {
            if (!targetSet.contains(currentPlayerId)) {
                teamPlayerMapper.releaseActiveAssignment(teamId, currentPlayerId);
            }
        }

        for (Long targetPlayerId : targetSet) {
            if (!currentSet.contains(targetPlayerId)) {
                TeamPlayer teamPlayer = new TeamPlayer();
                teamPlayer.setTeamId(teamId);
                teamPlayer.setPlayerId(targetPlayerId);
                teamPlayer.setStatus("ACTIVE");
                teamPlayerMapper.insert(teamPlayer);
            }
        }
    }

    @Override
    @Transactional
    public Integer deleteTeam(Long id) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        Team team = this.getById(id);
        if (team == null) {
            return 8;
        }
        if (!isAdmin(currentUserId)) {
            return 7;
        }
        List<Fixture> linkedFixtures = fixtureMapper.selectList(new QueryWrapper<Fixture>().eq("team_id", id));
        List<Long> cancelledFixtureIds = linkedFixtures.stream()
                .filter(fixture -> "CANCELLED".equalsIgnoreCase(fixture.getStatus()))
                .map(Fixture::getId)
                .toList();
        boolean hasNonCancelledFixtures = linkedFixtures.stream()
                .anyMatch(fixture -> !"CANCELLED".equalsIgnoreCase(fixture.getStatus()));
        if (hasNonCancelledFixtures) {
            return 14;
        }
        Integer trainingCount = trainingMapper.countByTeamId(id);
        if (trainingCount != null && trainingCount > 0) {
            return 15;
        }
        if (!cancelledFixtureIds.isEmpty()) {
            fixtureSquadMemberMapper.delete(new QueryWrapper<FixtureSquadMember>().in("fixture_id", cancelledFixtureIds));
            matchPlayerPerformanceMapper.delete(new QueryWrapper<MatchPlayerPerformance>().in("fixture_id", cancelledFixtureIds));
            fixtureMapper.delete(new QueryWrapper<Fixture>().in("id", cancelledFixtureIds));
        }
        teamPlayerMapper.deleteByTeamId(id);
        teamCoachMapper.deleteByTeamId(id);
        this.removeById(id);
        return 0;
    }

    private List<TeamPlayerVO> selectPlayersByTeamId(Long teamId) {
        return teamPlayerMapper.selectPlayerVOsByTeamId(teamId);
    }

    private boolean canViewTeam(Long teamId) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return true;
        }
        if (isAdmin(currentUserId)) {
            return true;
        }
        return true;
    }

    private boolean isAdmin(Long userId) {
        return userId != null && roleMapper.isAdmin(userId) > 0;
    }

    private boolean isCoach(Long userId) {
        if (userId == null) {
            return false;
        }
        String roleName = userMapper.getSystemRoleNameByUserId(userId);
        return roleName != null && "coach".equalsIgnoreCase(roleName.trim());
    }

    private boolean isHeadCoachOfTeam(Long teamId, Long userId) {
        if (teamId == null || userId == null) {
            return false;
        }
        Integer count = teamCoachMapper.countHeadCoachAssignment(teamId, userId);
        return count != null && count > 0;
    }

    private boolean canManageCoaches(Long teamId, Long userId) {
        return isAdmin(userId);
    }

    private void applyTeamPermissions(TeamCardVO team, Long currentUserId) {
        Long teamId = team.getId();
        boolean canEdit = isAdmin(currentUserId) || isHeadCoachOfTeam(teamId, currentUserId);
        team.setCanEdit(canEdit);
        team.setCanManageCoaches(isAdmin(currentUserId));
        team.setCanDelete(isAdmin(currentUserId));
    }

    private void applyTeamPermissions(TeamDetailVO team, Long currentUserId, Long teamId) {
        boolean canEdit = isAdmin(currentUserId) || isHeadCoachOfTeam(teamId, currentUserId);
        team.setCanEdit(canEdit);
        team.setCanManageCoaches(isAdmin(currentUserId));
        team.setCanDelete(isAdmin(currentUserId));
    }

    private boolean isEligibleCoach(Long coachUserId) {
        User user = userMapper.selectById(coachUserId);
        return user != null
                && TEAM_STATUS_ACTIVE.equalsIgnoreCase(normalizeUserStatus(user.getStatus()))
                && "Non-player".equalsIgnoreCase(user.getRole())
                && isCoach(coachUserId);
    }

    private boolean isTeamEligiblePlayer(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        String memberCategory = user.getRole();
        return TEAM_STATUS_ACTIVE.equalsIgnoreCase(normalizeUserStatus(user.getStatus()))
                && ("Player".equalsIgnoreCase(memberCategory) || "Junior Player".equalsIgnoreCase(memberCategory));
    }

    private boolean isPlayerAllowedForSection(Long userId, String sectionType) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        String memberCategory = user.getRole();
        if (SECTION_SENIOR.equalsIgnoreCase(sectionType)) {
            return "Player".equalsIgnoreCase(memberCategory);
        }
        if (SECTION_JUNIOR.equalsIgnoreCase(sectionType)) {
            return "Junior Player".equalsIgnoreCase(memberCategory);
        }
        return false;
    }

    private String normalizeTeamStatus(String status) {
        return "INACTIVE".equalsIgnoreCase(status) ? "INACTIVE" : TEAM_STATUS_ACTIVE;
    }

    private String normalizeUserStatus(String status) {
        return "FROZEN".equalsIgnoreCase(status) ? "FROZEN" : TEAM_STATUS_ACTIVE;
    }

    private String normalizeCoachRole(String coachRole) {
        return HEAD_COACH.equalsIgnoreCase(coachRole) ? HEAD_COACH : ASSISTANT_COACH;
    }
}
