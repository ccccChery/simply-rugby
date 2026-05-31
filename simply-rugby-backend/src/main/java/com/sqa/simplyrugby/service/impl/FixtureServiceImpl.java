package com.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.dto.FixtureRecordUpdateDTO;
import com.sqa.simplyrugby.dto.FixtureSaveDTO;
import com.sqa.simplyrugby.dto.FixtureSquadMemberSaveItemDTO;
import com.sqa.simplyrugby.dto.FixtureSquadSaveDTO;
import com.sqa.simplyrugby.entity.Fixture;
import com.sqa.simplyrugby.entity.FixturePeriodRecord;
import com.sqa.simplyrugby.entity.FixtureRecord;
import com.sqa.simplyrugby.entity.FixtureSquadMember;
import com.sqa.simplyrugby.entity.MatchPlayerPerformance;
import com.sqa.simplyrugby.entity.Player;
import com.sqa.simplyrugby.entity.Team;
import com.sqa.simplyrugby.entity.User;
import com.sqa.simplyrugby.mapper.FixtureMapper;
import com.sqa.simplyrugby.mapper.FixturePeriodRecordMapper;
import com.sqa.simplyrugby.mapper.FixtureRecordMapper;
import com.sqa.simplyrugby.mapper.FixtureSquadMemberMapper;
import com.sqa.simplyrugby.mapper.MatchPlayerPerformanceMapper;
import com.sqa.simplyrugby.mapper.PlayerMapper;
import com.sqa.simplyrugby.mapper.TeamCoachMapper;
import com.sqa.simplyrugby.mapper.TeamMapper;
import com.sqa.simplyrugby.mapper.TeamPlayerMapper;
import com.sqa.simplyrugby.mapper.UserMapper;
import com.sqa.simplyrugby.service.FixtureService;
import com.sqa.simplyrugby.vo.FixtureCardVO;
import com.sqa.simplyrugby.vo.FixtureDetailVO;
import com.sqa.simplyrugby.vo.FixturePlayerOptionVO;
import com.sqa.simplyrugby.vo.FixtureSquadPlayerVO;
import com.sqa.simplyrugby.vo.FixtureTeamOptionVO;
import com.sqa.simplyrugby.vo.MatchPerformanceDetailVO;
import com.sqa.simplyrugby.vo.MatchPlayerPerformanceVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FixtureServiceImpl extends ServiceImpl<FixtureMapper, Fixture> implements FixtureService {
    private static final String STATUS_SCHEDULED = "SCHEDULED";
    private static final String STATUS_COMPLETED = "COMPLETED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    private static final String RESULT_WON = "WON";
    private static final String RESULT_LOST = "LOST";
    private static final String RESULT_DREW = "DREW";
    private static final String SQUAD_STATUS_STARTER = "STARTER";
    private static final String SQUAD_STATUS_BENCH = "BENCH";
    private static final String SQUAD_STATUS_DID_NOT_PLAY = "DID_NOT_PLAY";
    private static final String HOME = "HOME";
    private static final String AWAY = "AWAY";
    private static final String PERIOD_FIRST_HALF = "FIRST_HALF";
    private static final String PERIOD_SECOND_HALF = "SECOND_HALF";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Resource
    private FixtureMapper fixtureMapper;

    @Resource
    private MatchPlayerPerformanceMapper performanceMapper;

    @Resource
    private FixtureRecordMapper fixtureRecordMapper;

    @Resource
    private FixturePeriodRecordMapper fixturePeriodRecordMapper;

    @Resource
    private FixtureSquadMemberMapper fixtureSquadMemberMapper;

    @Resource
    private TeamMapper teamMapper;

    @Resource
    private TeamCoachMapper teamCoachMapper;

    @Resource
    private TeamPlayerMapper teamPlayerMapper;

    @Resource
    private PlayerMapper playerMapper;

    @Resource
    private UserMapper userMapper;

    @Override
    public List<FixtureCardVO> getVisibleFixtures() {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        return this.list().stream()
                .sorted(Comparator
                        .comparingInt((Fixture fixture) -> statusSortOrder(fixture.getStatus()))
                        .thenComparing(Fixture::getMatchDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(fixture -> toCardVO(fixture, currentUserId))
                .toList();
    }

    @Override
    public FixtureDetailVO getFixtureDetail(Long id, boolean publicView) {
        if (id == null) {
            return null;
        }
        Fixture fixture = this.getById(id);
        if (fixture == null) {
            return null;
        }
        FixtureRecord fixtureRecord = getFixtureRecord(fixture.getId());
        Map<String, FixturePeriodRecord> periodRecordMap = getFixturePeriodRecordMap(fixture.getId());
        Team team = teamMapper.selectById(fixture.getTeamId());
        Long currentUserId = BaseContext.getUserIdThreadLocal();

        FixtureDetailVO vo = new FixtureDetailVO();
        vo.setId(fixture.getId());
        vo.setTeamId(fixture.getTeamId());
        vo.setTeamName(team == null ? "Unknown Team" : team.getName());
        vo.setTeamAgeGroup(team == null ? "" : team.getAgeGroup());
        vo.setOpponent(fixture.getOpponent());
        vo.setMatchDate(formatDateTime(fixture.getMatchDate()));
        vo.setVenue(fixture.getVenue());
        vo.setHomeAway(normalizeHomeAway(fixture.getHomeAway()));
        vo.setCompetition(fixtureRecord == null ? null : fixtureRecord.getCompetition());
        vo.setReferee(fixtureRecord == null ? null : fixtureRecord.getReferee());
        vo.setWeather(fixtureRecord == null ? null : fixtureRecord.getWeather());
        vo.setSummary(fixtureRecord == null ? null : fixtureRecord.getSummary());
        Integer ourScore = fixtureRecord == null ? null : fixtureRecord.getOurScore();
        Integer opponentScore = fixtureRecord == null ? null : fixtureRecord.getOpponentScore();
        vo.setResult(normalizeResult(null, ourScore, opponentScore));
        FixturePeriodRecord firstHalf = periodRecordMap.get(PERIOD_FIRST_HALF);
        FixturePeriodRecord secondHalf = periodRecordMap.get(PERIOD_SECOND_HALF);
        vo.setFirstHalfOurScore(firstHalf == null ? null : firstHalf.getOurScore());
        vo.setFirstHalfOpponentScore(firstHalf == null ? null : firstHalf.getOpponentScore());
        vo.setFirstHalfComments(firstHalf == null ? null : firstHalf.getComments());
        vo.setSecondHalfOurScore(secondHalf == null ? null : secondHalf.getOurScore());
        vo.setSecondHalfOpponentScore(secondHalf == null ? null : secondHalf.getOpponentScore());
        vo.setSecondHalfComments(secondHalf == null ? null : secondHalf.getComments());
        vo.setStatus(normalizeStatus(fixture.getStatus()));
        vo.setNotes(fixtureRecord == null ? null : fixtureRecord.getNotes());
        vo.setOurScore(ourScore);
        vo.setOpponentScore(opponentScore);
        vo.setCanEditFixture(canEditFixture(currentUserId, fixture.getStatus()));
        vo.setCanEditMatchRecord(!publicView && canEditMatchRecord(currentUserId));
        vo.setCanViewPerformance(!publicView && canViewPerformance(currentUserId));
        vo.setCanEditPerformance(!publicView && canEditPerformance(currentUserId, fixture.getTeamId()));
        vo.setCanManageSquad(!publicView && canEditPerformance(currentUserId, fixture.getTeamId()));
        List<MatchPlayerPerformanceVO> performances = vo.isCanViewPerformance() ? getPerformanceVOsByFixtureId(fixture.getId()) : List.of();
        vo.setSquadPlayers(getSquadPlayers(fixture.getId(), fixture.getTeamId(), performances));
        vo.setPerformances(performances);
        return vo;
    }

    @Override
    public MatchPerformanceDetailVO getPerformanceDetail(Long fixtureId, Long playerId, boolean publicView) {
        if (fixtureId == null || playerId == null) {
            return null;
        }
        Fixture fixture = this.getById(fixtureId);
        if (fixture == null) {
            return null;
        }
        Player player = playerMapper.selectById(playerId);
        if (player == null || !playerBelongsToActiveTeam(player.getId(), fixture.getTeamId())) {
            return null;
        }
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (publicView || !canViewPerformance(currentUserId)) {
            return null;
        }

        Team team = teamMapper.selectById(fixture.getTeamId());
        User playerUser = userMapper.selectById(player.getUserId());
        MatchPlayerPerformance performance = performanceMapper.selectOne(
                new LambdaQueryWrapper<MatchPlayerPerformance>()
                        .eq(MatchPlayerPerformance::getFixtureId, fixtureId)
                        .eq(MatchPlayerPerformance::getPlayerId, playerId)
                        .last("LIMIT 1")
        );

        MatchPerformanceDetailVO vo = new MatchPerformanceDetailVO();
        vo.setId(performance == null ? null : performance.getId());
        vo.setFixtureId(fixture.getId());
        vo.setTeamId(fixture.getTeamId());
        vo.setPlayerId(player.getId());
        vo.setCoachId(performance == null ? null : performance.getCoachId());
        vo.setFixtureTeamName(team == null ? "Unknown Team" : team.getName());
        vo.setOpponent(fixture.getOpponent());
        vo.setFixtureDate(formatDateTime(fixture.getMatchDate()));
        vo.setVenue(fixture.getVenue());
        vo.setStatus(normalizeStatus(fixture.getStatus()));
        vo.setPlayerName(playerUser == null ? "Unknown Player" : playerUser.getNickName());
        vo.setMemberCategory(playerUser == null ? "" : playerUser.getRole());
        vo.setCoachName(resolveCoachName(performance == null ? null : performance.getCoachId()));
        vo.setPosition(performance == null ? normalizePosition(player.getPosition()) : normalizePosition(performance.getPosition()));
        vo.setStarter(performance != null && Boolean.TRUE.equals(performance.getStarter()));
        vo.setMinutesPlayed(defaultNumber(performance == null ? 0 : performance.getMinutesPlayed()));
        vo.setTries(defaultNumber(performance == null ? 0 : performance.getTries()));
        vo.setAssists(defaultNumber(performance == null ? 0 : performance.getAssists()));
        vo.setTacklesMade(defaultNumber(performance == null ? 0 : performance.getTacklesMade()));
        vo.setKicks(defaultNumber(performance == null ? 0 : performance.getKicks()));
        vo.setYellowCards(defaultNumber(performance == null ? 0 : performance.getYellowCards()));
        vo.setRedCards(defaultNumber(performance == null ? 0 : performance.getRedCards()));
        vo.setPenaltiesConceded(defaultNumber(performance == null ? 0 : performance.getPenaltiesConceded()));
        vo.setLineBreaks(defaultNumber(performance == null ? 0 : performance.getLineBreaks()));
        vo.setTurnoversWon(defaultNumber(performance == null ? 0 : performance.getTurnoversWon()));
        vo.setComments(performance == null ? "" : performance.getComments());
        vo.setCanView(true);
        vo.setCanEdit(canEditPerformance(currentUserId, fixture.getTeamId()));
        return vo;
    }

    @Override
    public List<FixtureTeamOptionVO> getTeamOptions() {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (!hasScheduleAssistantRole(currentUserId)) {
            return List.of();
        }
        return teamMapper.selectList(new LambdaQueryWrapper<Team>()
                        .eq(Team::getStatus, "ACTIVE")
                        .orderByAsc(Team::getName))
                .stream()
                .map(team -> {
                    FixtureTeamOptionVO item = new FixtureTeamOptionVO();
                    item.setId(team.getId());
                    item.setName(team.getName());
                    item.setAgeGroup(team.getAgeGroup());
                    return item;
                })
                .toList();
    }

    @Override
    public List<FixturePlayerOptionVO> getPlayerOptions(Long teamId) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (!canEditPerformance(currentUserId, teamId)) {
            return List.of();
        }
        List<Player> players = selectPlayersByActiveTeamId(teamId);
        List<FixturePlayerOptionVO> result = new ArrayList<>();
        for (Player player : players) {
            User user = userMapper.selectById(player.getUserId());
            if (user == null) {
                continue;
            }
            FixturePlayerOptionVO item = new FixturePlayerOptionVO();
            item.setPlayerId(player.getId());
            item.setUserId(user.getId());
            item.setNickName(user.getNickName());
            item.setMemberCategory(user.getRole());
            item.setPosition(normalizePosition(player.getPosition()));
            result.add(item);
        }
        return result;
    }

    @Override
    @Transactional
    public Integer saveFixture(FixtureSaveDTO dto) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (!hasScheduleAssistantRole(currentUserId)) {
            return 2;
        }
        if (dto == null
                || dto.getTeamId() == null
                || isBlank(dto.getOpponent())
                || dto.getMatchDate() == null
                || isBlank(dto.getVenue())
                || isBlank(dto.getHomeAway())) {
            return 1;
        }
        Team team = teamMapper.selectById(dto.getTeamId());
        if (team == null) {
            return 3;
        }

        Fixture fixture = dto.getId() == null ? null : this.getById(dto.getId());
        if (dto.getId() != null && fixture == null) {
            return 4;
        }
        if (fixture != null && !dto.getTeamId().equals(fixture.getTeamId()) && hasPerformanceRecord(fixture.getId())) {
            return 5;
        }
        if (fixture != null && !STATUS_SCHEDULED.equals(normalizeStatus(fixture.getStatus()))) {
            return 6;
        }

        if (fixture == null) {
            fixture = new Fixture();
            fixture.setStatus(STATUS_SCHEDULED);
        }
        fixture.setTeamId(dto.getTeamId());
        fixture.setOpponent(dto.getOpponent().trim());
        fixture.setMatchDate(dto.getMatchDate());
        fixture.setVenue(dto.getVenue().trim());
        fixture.setHomeAway(normalizeHomeAway(dto.getHomeAway()));

        if (fixture.getId() == null) {
            this.save(fixture);
        } else {
            this.updateById(fixture);
        }
        return 0;
    }

    @Override
    @Transactional
    public Integer updateMatchRecord(FixtureRecordUpdateDTO dto) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (dto == null || dto.getId() == null || isBlank(dto.getStatus())) {
            return 1;
        }
        Fixture fixture = this.getById(dto.getId());
        if (fixture == null) {
            return 3;
        }
        if (!canEditMatchRecord(currentUserId)) {
            return 2;
        }
        String normalizedStatus = normalizeStatus(dto.getStatus());
        Integer normalizedOurScore = normalizeNullableNumber(dto.getOurScore());
        Integer normalizedOpponentScore = normalizeNullableNumber(dto.getOpponentScore());
        Integer firstHalfOurScore = normalizeNullableNumber(dto.getFirstHalfOurScore());
        Integer firstHalfOpponentScore = normalizeNullableNumber(dto.getFirstHalfOpponentScore());
        Integer secondHalfOurScore = normalizeNullableNumber(dto.getSecondHalfOurScore());
        Integer secondHalfOpponentScore = normalizeNullableNumber(dto.getSecondHalfOpponentScore());

        boolean anyHalfScoreProvided = firstHalfOurScore != null
                || firstHalfOpponentScore != null
                || secondHalfOurScore != null
                || secondHalfOpponentScore != null;
        boolean allHalfScoresProvided = firstHalfOurScore != null
                && firstHalfOpponentScore != null
                && secondHalfOurScore != null
                && secondHalfOpponentScore != null;

        if (STATUS_COMPLETED.equals(normalizedStatus)) {
            if (fixture.getMatchDate() != null && LocalDateTime.now().isBefore(fixture.getMatchDate())) {
                return 7;
            }
            if (normalizedOurScore == null || normalizedOpponentScore == null) {
                return 4;
            }
        }
        if (anyHalfScoreProvided && !allHalfScoresProvided) {
            return 5;
        }
        if (allHalfScoresProvided && normalizedOurScore != null && normalizedOpponentScore != null) {
            if (!normalizedOurScore.equals(firstHalfOurScore + secondHalfOurScore)
                    || !normalizedOpponentScore.equals(firstHalfOpponentScore + secondHalfOpponentScore)) {
                return 6;
            }
        }

        FixtureRecord fixtureRecord = getFixtureRecord(fixture.getId());
        if (fixtureRecord == null) {
            fixtureRecord = new FixtureRecord();
            fixtureRecord.setFixtureId(fixture.getId());
        }
        fixtureRecord.setCompetition(trimToNull(dto.getCompetition()));
        fixtureRecord.setReferee(trimToNull(dto.getReferee()));
        fixtureRecord.setWeather(trimToNull(dto.getWeather()));
        fixtureRecord.setSummary(trimToNull(dto.getSummary()));
        fixtureRecord.setOurScore(normalizedOurScore);
        fixtureRecord.setOpponentScore(normalizedOpponentScore);
        fixtureRecord.setNotes(trimToNull(dto.getNotes()));
        fixtureRecord.setRecordedBy(currentUserId);
        saveOrUpdateFixtureRecord(fixtureRecord);

        saveOrUpdateFixturePeriodRecord(fixture.getId(), PERIOD_FIRST_HALF, firstHalfOurScore, firstHalfOpponentScore, trimToNull(dto.getFirstHalfComments()));
        saveOrUpdateFixturePeriodRecord(fixture.getId(), PERIOD_SECOND_HALF, secondHalfOurScore, secondHalfOpponentScore, trimToNull(dto.getSecondHalfComments()));

        fixture.setStatus(normalizedStatus);
        this.updateById(fixture);
        return 0;
    }

    @Override
    @Transactional
    public Integer saveFixtureSquad(FixtureSquadSaveDTO dto) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (dto == null || dto.getFixtureId() == null || dto.getMembers() == null || dto.getMembers().isEmpty()) {
            return 1;
        }
        Fixture fixture = this.getById(dto.getFixtureId());
        if (fixture == null) {
            return 3;
        }
        if (!canEditPerformance(currentUserId, fixture.getTeamId())) {
            return 2;
        }

        List<Player> teamPlayers = selectPlayersByActiveTeamId(fixture.getTeamId());
        List<Long> teamPlayerIds = teamPlayers.stream().map(Player::getId).toList();
        Set<Long> submittedPlayerIds = new HashSet<>();
        for (FixtureSquadMemberSaveItemDTO item : dto.getMembers()) {
            if (item == null || item.getPlayerId() == null || !teamPlayerIds.contains(item.getPlayerId())) {
                return 4;
            }
            if (!submittedPlayerIds.add(item.getPlayerId())) {
                return 5;
            }
        }

        fixtureSquadMemberMapper.delete(new LambdaQueryWrapper<FixtureSquadMember>()
                .eq(FixtureSquadMember::getFixtureId, fixture.getId()));

        for (FixtureSquadMemberSaveItemDTO item : dto.getMembers()) {
            FixtureSquadMember squadMember = new FixtureSquadMember();
            squadMember.setFixtureId(fixture.getId());
            squadMember.setPlayerId(item.getPlayerId());
            squadMember.setSquadStatus(normalizeSquadStatus(item.getSquadStatus()));
            squadMember.setPosition(normalizePosition(item.getPosition()));
            squadMember.setMinutesPlayed(defaultNumber(item.getMinutesPlayed()));
            fixtureSquadMemberMapper.insert(squadMember);

            syncPerformanceFromSquadSelection(currentUserId, fixture.getId(), squadMember);
        }
        return 0;
    }

    @Override
    @Transactional
    public Integer savePerformance(MatchPlayerPerformance performance) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (performance == null || performance.getFixtureId() == null || performance.getPlayerId() == null) {
            return 1;
        }
        Fixture fixture = this.getById(performance.getFixtureId());
        if (fixture == null) {
            return 3;
        }
        if (!canEditPerformance(currentUserId, fixture.getTeamId())) {
            return 2;
        }
        Player player = playerMapper.selectById(performance.getPlayerId());
        if (player == null) {
            return 4;
        }
        if (!playerBelongsToActiveTeam(player.getId(), fixture.getTeamId())) {
            return 5;
        }

        MatchPlayerPerformance existing = performanceMapper.selectOne(
                new LambdaQueryWrapper<MatchPlayerPerformance>()
                        .eq(MatchPlayerPerformance::getFixtureId, performance.getFixtureId())
                        .eq(MatchPlayerPerformance::getPlayerId, performance.getPlayerId())
                        .last("LIMIT 1")
        );

        if (existing == null) {
            performance.setId(null);
            performance.setCoachId(currentUserId);
            performance.setPosition(normalizePosition(performance.getPosition()));
            performance.setStarter(Boolean.TRUE.equals(performance.getStarter()));
            normalizePerformanceNumbers(performance);
            performanceMapper.insert(performance);
        } else {
            existing.setCoachId(currentUserId);
            existing.setPosition(normalizePosition(performance.getPosition()));
            existing.setStarter(Boolean.TRUE.equals(performance.getStarter()));
            existing.setMinutesPlayed(defaultNumber(performance.getMinutesPlayed()));
            existing.setTries(defaultNumber(performance.getTries()));
            existing.setAssists(defaultNumber(performance.getAssists()));
            existing.setTacklesMade(defaultNumber(performance.getTacklesMade()));
            existing.setKicks(defaultNumber(performance.getKicks()));
            existing.setYellowCards(defaultNumber(performance.getYellowCards()));
            existing.setRedCards(defaultNumber(performance.getRedCards()));
            existing.setPenaltiesConceded(defaultNumber(performance.getPenaltiesConceded()));
            existing.setLineBreaks(defaultNumber(performance.getLineBreaks()));
            existing.setTurnoversWon(defaultNumber(performance.getTurnoversWon()));
            existing.setComments(trimToNull(performance.getComments()));
            performanceMapper.updateById(existing);
        }
        syncSquadFromPerformance(performance.getFixtureId(), performance.getPlayerId(), performance.getPosition(), Boolean.TRUE.equals(performance.getStarter()), defaultNumber(performance.getMinutesPlayed()));
        return 0;
    }

    private FixtureCardVO toCardVO(Fixture fixture, Long currentUserId) {
        Team team = teamMapper.selectById(fixture.getTeamId());
        FixtureRecord fixtureRecord = getFixtureRecord(fixture.getId());
        FixtureCardVO vo = new FixtureCardVO();
        vo.setId(fixture.getId());
        vo.setTeamId(fixture.getTeamId());
        vo.setTeamName(team == null ? "Unknown Team" : team.getName());
        vo.setTeamAgeGroup(team == null ? "" : team.getAgeGroup());
        vo.setOpponent(fixture.getOpponent());
        vo.setMatchDate(formatDateTime(fixture.getMatchDate()));
        vo.setVenue(fixture.getVenue());
        vo.setHomeAway(normalizeHomeAway(fixture.getHomeAway()));
        vo.setStatus(normalizeStatus(fixture.getStatus()));
        vo.setOurScore(fixtureRecord == null ? null : fixtureRecord.getOurScore());
        vo.setOpponentScore(fixtureRecord == null ? null : fixtureRecord.getOpponentScore());
        vo.setCanEditFixture(canEditFixture(currentUserId, fixture.getStatus()));
        vo.setCanEditPerformance(canEditPerformance(currentUserId, fixture.getTeamId()));
        vo.setCanEditMatchRecord(canEditMatchRecord(currentUserId));
        return vo;
    }

    private List<MatchPlayerPerformanceVO> getPerformanceVOsByFixtureId(Long fixtureId) {
        return performanceMapper.selectList(
                        new LambdaQueryWrapper<MatchPlayerPerformance>()
                                .eq(MatchPlayerPerformance::getFixtureId, fixtureId)
                                .orderByDesc(MatchPlayerPerformance::getStarter)
                                .orderByAsc(MatchPlayerPerformance::getPosition)
                                .orderByAsc(MatchPlayerPerformance::getId))
                .stream()
                .map(this::toPerformanceVO)
                .toList();
    }

    private List<FixtureSquadPlayerVO> getSquadPlayers(Long fixtureId, Long teamId, List<MatchPlayerPerformanceVO> performances) {
        List<FixtureSquadMember> squadMembers = fixtureSquadMemberMapper.selectList(
                new LambdaQueryWrapper<FixtureSquadMember>()
                        .eq(FixtureSquadMember::getFixtureId, fixtureId)
                        .orderByAsc(FixtureSquadMember::getId)
        );
        if (squadMembers.isEmpty()) {
            return List.of();
        }
        List<Player> teamPlayers = selectPlayersByActiveTeamId(teamId);
        List<FixtureSquadPlayerVO> squadPlayers = new ArrayList<>();
        for (FixtureSquadMember squadMember : squadMembers) {
            Player player = teamPlayers.stream()
                    .filter(item -> item.getId().equals(squadMember.getPlayerId()))
                    .findFirst()
                    .orElse(null);
            if (player == null) {
                continue;
            }
            User playerUser = userMapper.selectById(player.getUserId());
            if (playerUser == null) {
                continue;
            }
            MatchPlayerPerformanceVO performance = performances.stream()
                    .filter(item -> item.getPlayerId() != null && item.getPlayerId().equals(player.getId()))
                    .findFirst()
                    .orElse(null);
            String normalizedSquadStatus = normalizeSquadStatus(squadMember.getSquadStatus());
            FixtureSquadPlayerVO item = new FixtureSquadPlayerVO();
            item.setPlayerId(player.getId());
            item.setUserId(playerUser.getId());
            item.setPerformanceId(performance == null ? null : performance.getId());
            item.setNickName(playerUser.getNickName());
            item.setMemberCategory(playerUser.getRole());
            item.setSquadStatus(normalizedSquadStatus);
            item.setPosition(!isBlank(squadMember.getPosition()) ? normalizePosition(squadMember.getPosition()) : (performance == null ? normalizePosition(player.getPosition()) : normalizePosition(performance.getPosition())));
            item.setStarter(SQUAD_STATUS_STARTER.equals(normalizedSquadStatus));
            item.setPlayed(!SQUAD_STATUS_DID_NOT_PLAY.equals(normalizedSquadStatus));
            item.setMinutesPlayed(performance == null ? defaultNumber(squadMember.getMinutesPlayed()) : defaultNumber(performance.getMinutesPlayed()));
            item.setHasPerformance(performance != null);
            item.setSelected(true);
            squadPlayers.add(item);
        }
        return squadPlayers;
    }

    private MatchPlayerPerformanceVO toPerformanceVO(MatchPlayerPerformance performance) {
        MatchPlayerPerformanceVO vo = new MatchPlayerPerformanceVO();
        vo.setId(performance.getId());
        vo.setFixtureId(performance.getFixtureId());
        vo.setPlayerId(performance.getPlayerId());
        vo.setCoachId(performance.getCoachId());
        Player player = playerMapper.selectById(performance.getPlayerId());
        User playerUser = player == null ? null : userMapper.selectById(player.getUserId());
        User coachUser = performance.getCoachId() == null ? null : userMapper.selectById(performance.getCoachId());
        vo.setPlayerName(playerUser == null ? "Unknown Player" : playerUser.getNickName());
        vo.setMemberCategory(playerUser == null ? "" : playerUser.getRole());
        vo.setCoachName(coachUser == null ? "Unknown Coach" : coachUser.getNickName());
        vo.setPosition(normalizePosition(performance.getPosition()));
        vo.setStarter(Boolean.TRUE.equals(performance.getStarter()));
        vo.setMinutesPlayed(defaultNumber(performance.getMinutesPlayed()));
        vo.setTries(defaultNumber(performance.getTries()));
        vo.setAssists(defaultNumber(performance.getAssists()));
        vo.setTacklesMade(defaultNumber(performance.getTacklesMade()));
        vo.setKicks(defaultNumber(performance.getKicks()));
        vo.setYellowCards(defaultNumber(performance.getYellowCards()));
        vo.setRedCards(defaultNumber(performance.getRedCards()));
        vo.setPenaltiesConceded(defaultNumber(performance.getPenaltiesConceded()));
        vo.setLineBreaks(defaultNumber(performance.getLineBreaks()));
        vo.setTurnoversWon(defaultNumber(performance.getTurnoversWon()));
        vo.setComments(performance.getComments());
        return vo;
    }

    private String resolveCoachName(Long coachId) {
        if (coachId == null) {
            return "";
        }
        User coachUser = userMapper.selectById(coachId);
        return coachUser == null ? "" : coachUser.getNickName();
    }

    private FixtureRecord getFixtureRecord(Long fixtureId) {
        if (fixtureId == null) {
            return null;
        }
        return fixtureRecordMapper.selectOne(
                new LambdaQueryWrapper<FixtureRecord>()
                        .eq(FixtureRecord::getFixtureId, fixtureId)
                        .last("LIMIT 1")
        );
    }

    private Map<String, FixturePeriodRecord> getFixturePeriodRecordMap(Long fixtureId) {
        if (fixtureId == null) {
            return Map.of();
        }
        return fixturePeriodRecordMapper.selectList(
                        new LambdaQueryWrapper<FixturePeriodRecord>()
                                .eq(FixturePeriodRecord::getFixtureId, fixtureId)
                ).stream()
                .collect(Collectors.toMap(FixturePeriodRecord::getPeriodType, Function.identity(), (left, right) -> left));
    }

    private List<Player> selectPlayersByActiveTeamId(Long teamId) {
        if (teamId == null) {
            return List.of();
        }
        List<Long> playerIds = teamPlayerMapper.selectActivePlayerIdsByTeamId(teamId);
        if (playerIds == null || playerIds.isEmpty()) {
            return List.of();
        }
        return playerMapper.selectBatchIds(playerIds);
    }

    private boolean playerBelongsToActiveTeam(Long playerId, Long teamId) {
        if (playerId == null || teamId == null) {
            return false;
        }
        Long activeTeamId = teamPlayerMapper.selectActiveTeamIdByPlayerId(playerId);
        return teamId.equals(activeTeamId);
    }

    private void saveOrUpdateFixtureRecord(FixtureRecord fixtureRecord) {
        if (fixtureRecord.getId() == null) {
            fixtureRecordMapper.insert(fixtureRecord);
            return;
        }
        fixtureRecordMapper.updateById(fixtureRecord);
    }

    private void saveOrUpdateFixturePeriodRecord(Long fixtureId, String periodType, Integer ourScore, Integer opponentScore, String comments) {
        FixturePeriodRecord record = fixturePeriodRecordMapper.selectOne(
                new LambdaQueryWrapper<FixturePeriodRecord>()
                        .eq(FixturePeriodRecord::getFixtureId, fixtureId)
                        .eq(FixturePeriodRecord::getPeriodType, periodType)
                        .last("LIMIT 1")
        );
        boolean hasContent = ourScore != null || opponentScore != null || !isBlank(comments);
        if (record == null && !hasContent) {
            return;
        }
        if (record == null) {
            record = new FixturePeriodRecord();
            record.setFixtureId(fixtureId);
            record.setPeriodType(periodType);
            record.setOurScore(ourScore);
            record.setOpponentScore(opponentScore);
            record.setComments(comments);
            fixturePeriodRecordMapper.insert(record);
            return;
        }
        record.setOurScore(ourScore);
        record.setOpponentScore(opponentScore);
        record.setComments(comments);
        fixturePeriodRecordMapper.updateById(record);
    }

    private boolean canViewPerformance(Long userId) {
        if (userId == null) {
            return false;
        }
        String systemRoleName = userMapper.getSystemRoleNameByUserId(userId);
        if (systemRoleName == null) {
            return false;
        }
        String normalized = systemRoleName.trim();
        return "coach".equalsIgnoreCase(normalized)
                || "member secretary".equalsIgnoreCase(normalized);
    }

    private boolean canEditFixture(Long userId, String fixtureStatus) {
        return hasScheduleAssistantRole(userId)
                && STATUS_SCHEDULED.equals(normalizeStatus(fixtureStatus));
    }

    private boolean hasScheduleAssistantRole(Long userId) {
        if (userId == null) {
            return false;
        }
        String systemRoleName = userMapper.getSystemRoleNameByUserId(userId);
        return systemRoleName != null && "schedule assistant".equalsIgnoreCase(systemRoleName.trim());
    }

    private boolean canEditMatchRecord(Long userId) {
        return hasScheduleAssistantRole(userId);
    }

    private boolean canEditPerformance(Long userId, Long teamId) {
        if (userId == null || teamId == null) {
            return false;
        }
        String systemRoleName = userMapper.getSystemRoleNameByUserId(userId);
        if (systemRoleName == null || !"coach".equalsIgnoreCase(systemRoleName.trim())) {
            return false;
        }
        Integer assignmentCount = teamCoachMapper.countCoachAssignment(teamId, userId);
        return assignmentCount != null && assignmentCount > 0;
    }

    private boolean hasPerformanceRecord(Long fixtureId) {
        Long count = performanceMapper.selectCount(
                new LambdaQueryWrapper<MatchPlayerPerformance>()
                        .eq(MatchPlayerPerformance::getFixtureId, fixtureId)
        );
        return count != null && count > 0;
    }

    private void normalizePerformanceNumbers(MatchPlayerPerformance performance) {
        performance.setMinutesPlayed(defaultNumber(performance.getMinutesPlayed()));
        performance.setTries(defaultNumber(performance.getTries()));
        performance.setAssists(defaultNumber(performance.getAssists()));
        performance.setTacklesMade(defaultNumber(performance.getTacklesMade()));
        performance.setKicks(defaultNumber(performance.getKicks()));
        performance.setYellowCards(defaultNumber(performance.getYellowCards()));
        performance.setRedCards(defaultNumber(performance.getRedCards()));
        performance.setPenaltiesConceded(defaultNumber(performance.getPenaltiesConceded()));
        performance.setLineBreaks(defaultNumber(performance.getLineBreaks()));
        performance.setTurnoversWon(defaultNumber(performance.getTurnoversWon()));
        performance.setComments(trimToNull(performance.getComments()));
    }

    private void syncPerformanceFromSquadSelection(Long currentUserId, Long fixtureId, FixtureSquadMember squadMember) {
        MatchPlayerPerformance existing = performanceMapper.selectOne(
                new LambdaQueryWrapper<MatchPlayerPerformance>()
                        .eq(MatchPlayerPerformance::getFixtureId, fixtureId)
                        .eq(MatchPlayerPerformance::getPlayerId, squadMember.getPlayerId())
                        .last("LIMIT 1")
        );
        if (existing == null) {
            return;
        }
        existing.setCoachId(currentUserId);
        existing.setPosition(normalizePosition(squadMember.getPosition()));
        existing.setStarter(SQUAD_STATUS_STARTER.equals(normalizeSquadStatus(squadMember.getSquadStatus())));
        existing.setMinutesPlayed(defaultNumber(squadMember.getMinutesPlayed()));
        performanceMapper.updateById(existing);
    }

    private void syncSquadFromPerformance(Long fixtureId, Long playerId, String position, boolean starter, Integer minutesPlayed) {
        if (fixtureId == null || playerId == null) {
            return;
        }
        FixtureSquadMember squadMember = fixtureSquadMemberMapper.selectOne(
                new LambdaQueryWrapper<FixtureSquadMember>()
                        .eq(FixtureSquadMember::getFixtureId, fixtureId)
                        .eq(FixtureSquadMember::getPlayerId, playerId)
                        .last("LIMIT 1")
        );
        String squadStatus = starter
                ? SQUAD_STATUS_STARTER
                : (defaultNumber(minutesPlayed) > 0 ? SQUAD_STATUS_BENCH : SQUAD_STATUS_DID_NOT_PLAY);
        if (squadMember == null) {
            squadMember = new FixtureSquadMember();
            squadMember.setFixtureId(fixtureId);
            squadMember.setPlayerId(playerId);
            squadMember.setSquadStatus(squadStatus);
            squadMember.setPosition(normalizePosition(position));
            squadMember.setMinutesPlayed(defaultNumber(minutesPlayed));
            fixtureSquadMemberMapper.insert(squadMember);
            return;
        }
        squadMember.setSquadStatus(squadStatus);
        squadMember.setPosition(normalizePosition(position));
        squadMember.setMinutesPlayed(defaultNumber(minutesPlayed));
        fixtureSquadMemberMapper.updateById(squadMember);
    }

    private Integer defaultNumber(Integer value) {
        return value == null ? 0 : Math.max(value, 0);
    }

    private int statusSortOrder(String status) {
        String value = normalizeStatus(status);
        if (STATUS_SCHEDULED.equals(value)) {
            return 0;
        }
        if (STATUS_COMPLETED.equals(value)) {
            return 1;
        }
        return 2;
    }

    private String normalizeStatus(String status) {
        if (STATUS_COMPLETED.equalsIgnoreCase(status)) {
            return STATUS_COMPLETED;
        }
        if (STATUS_CANCELLED.equalsIgnoreCase(status)) {
            return STATUS_CANCELLED;
        }
        return STATUS_SCHEDULED;
    }

    private String normalizeResult(String result, Integer ourScore, Integer opponentScore) {
        if (RESULT_WON.equalsIgnoreCase(result)) {
            return RESULT_WON;
        }
        if (RESULT_LOST.equalsIgnoreCase(result)) {
            return RESULT_LOST;
        }
        if (RESULT_DREW.equalsIgnoreCase(result)) {
            return RESULT_DREW;
        }
        if (ourScore == null || opponentScore == null) {
            return null;
        }
        if (ourScore > opponentScore) {
            return RESULT_WON;
        }
        if (ourScore < opponentScore) {
            return RESULT_LOST;
        }
        return RESULT_DREW;
    }

    private String normalizeHomeAway(String homeAway) {
        if (AWAY.equalsIgnoreCase(homeAway)) {
            return AWAY;
        }
        return HOME;
    }

    private String normalizePosition(String position) {
        if (position == null) {
            return "";
        }
        List<String> allowed = List.of("Full back", "Wing", "Centre", "Fly half", "Scrum half", "Hooker", "Prop", "2nd row", "Back row");
        return allowed.stream()
                .filter(item -> item.equalsIgnoreCase(position.trim()))
                .findFirst()
                .orElse("");
    }

    private String normalizeSquadStatus(String squadStatus) {
        if (SQUAD_STATUS_STARTER.equalsIgnoreCase(squadStatus)) {
            return SQUAD_STATUS_STARTER;
        }
        if (SQUAD_STATUS_DID_NOT_PLAY.equalsIgnoreCase(squadStatus)) {
            return SQUAD_STATUS_DID_NOT_PLAY;
        }
        return SQUAD_STATUS_BENCH;
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "" : value.format(DATE_TIME_FORMATTER);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private Integer normalizeNullableNumber(Integer value) {
        if (value == null) {
            return null;
        }
        return Math.max(value, 0);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
