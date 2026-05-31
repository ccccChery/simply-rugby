package com.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.dto.TrainingAttendanceMemberSaveDTO;
import com.sqa.simplyrugby.dto.TrainingAttendanceSaveDTO;
import com.sqa.simplyrugby.dto.TrainingSaveDTO;
import com.sqa.simplyrugby.entity.Player;
import com.sqa.simplyrugby.entity.Team;
import com.sqa.simplyrugby.entity.Training;
import com.sqa.simplyrugby.entity.TrainingAttendance;
import com.sqa.simplyrugby.entity.TrainingRecord;
import com.sqa.simplyrugby.entity.User;
import com.sqa.simplyrugby.mapper.PlayerMapper;
import com.sqa.simplyrugby.mapper.RoleMapper;
import com.sqa.simplyrugby.mapper.TeamCoachMapper;
import com.sqa.simplyrugby.mapper.TeamMapper;
import com.sqa.simplyrugby.mapper.TeamPlayerMapper;
import com.sqa.simplyrugby.mapper.TrainingAttendanceMapper;
import com.sqa.simplyrugby.mapper.TrainingMapper;
import com.sqa.simplyrugby.mapper.TrainingRecordMapper;
import com.sqa.simplyrugby.mapper.UserMapper;
import com.sqa.simplyrugby.service.TrainingService;
import com.sqa.simplyrugby.vo.TeamCardVO;
import com.sqa.simplyrugby.vo.TeamPlayerOptionVO;
import com.sqa.simplyrugby.vo.TrainingAttendanceVO;
import com.sqa.simplyrugby.vo.TrainingCardVO;
import com.sqa.simplyrugby.vo.TrainingDetailVO;
import com.sqa.simplyrugby.vo.TrainingPlayerOptionVO;
import com.sqa.simplyrugby.vo.TrainingTeamOptionVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class TrainingServiceImpl implements TrainingService {
    private static final String TRAINING_STATUS_SCHEDULED = "SCHEDULED";
    private static final String TRAINING_STATUS_COMPLETED = "COMPLETED";
    private static final String TRAINING_STATUS_CANCELLED = "CANCELLED";
    private static final String ATTENDANCE_PLANNED = "PLANNED";
    private static final String ATTENDANCE_PRESENT = "PRESENT";
    private static final String ATTENDANCE_ABSENT = "ABSENT";
    private static final String ATTENDANCE_LATE = "LATE";
    private static final String ATTENDANCE_EXCUSED = "EXCUSED";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Resource
    private TrainingMapper trainingMapper;

    @Resource
    private TrainingAttendanceMapper trainingAttendanceMapper;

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

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private TrainingRecordMapper trainingRecordMapper;

    @Override
    public List<TrainingCardVO> getVisibleTrainings() {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return List.of();
        }

        List<Training> trainings = selectVisibleTrainingEntities(currentUserId);
        return trainings.stream()
                .sorted(Comparator
                        .comparingInt((Training training) -> statusSortOrder(training.getStatus()))
                        .thenComparing(Training::getTrainingDate, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(training -> toCardVO(training, currentUserId))
                .toList();
    }

    @Override
    public TrainingDetailVO getTrainingDetail(Long id) {
        if (id == null) {
            return null;
        }
        Training training = trainingMapper.selectById(id);
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (training == null || !canViewTraining(currentUserId, training)) {
            return null;
        }

        Team team = teamMapper.selectById(training.getTeamId());
        TrainingRecord trainingRecord = getTrainingRecord(training.getId());
        TrainingDetailVO vo = new TrainingDetailVO();
        vo.setId(training.getId());
        vo.setTeamId(training.getTeamId());
        vo.setTeamName(team == null ? "Unknown Team" : team.getName());
        vo.setTeamAgeGroup(team == null ? "" : team.getAgeGroup());
        vo.setCoachName(resolveCoachName(training.getCoachUserId()));
        vo.setTitle(training.getTitle());
        vo.setTrainingDate(formatDateTime(training.getTrainingDate()));
        vo.setEndTime(formatDateTime(training.getEndTime()));
        vo.setVenue(training.getVenue());
        vo.setFocus(trainingRecord == null ? null : trainingRecord.getFocus());
        vo.setActivities(trainingRecord == null ? null : trainingRecord.getActivities());
        vo.setAccidentsInjuries(trainingRecord == null ? null : trainingRecord.getAccidentsInjuries());
        vo.setNotes(trainingRecord == null ? null : trainingRecord.getNotes());
        vo.setStatus(normalizeTrainingStatus(training.getStatus()));
        vo.setCanEditTraining(canEditTraining(currentUserId, training));
        vo.setCanManageAttendance(canManageAttendance(currentUserId, training));
        vo.setParticipants(selectAttendanceByTrainingId(training.getId()));
        return vo;
    }

    @Override
    public List<TrainingTeamOptionVO> getTeamOptions() {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null || !isCoach(currentUserId)) {
            return List.of();
        }

        return teamMapper.selectTeamCardsByHeadCoachUserId(currentUserId).stream()
                .map(this::toTeamOption)
                .toList();
    }

    @Override
    public List<TrainingPlayerOptionVO> getPlayerOptions(Long teamId, Long trainingId) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (!canAccessTrainingPlayerPool(currentUserId, teamId, trainingId)) {
            return List.of();
        }

        return teamPlayerMapper.selectTrainingPlayerOptionsByTeamId(teamId).stream()
                .map(this::toPlayerOption)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    @Transactional
    public Integer saveTraining(TrainingSaveDTO dto) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (dto == null || dto.getTeamId() == null || isBlank(dto.getTitle()) || dto.getTrainingDate() == null || dto.getEndTime() == null || isBlank(dto.getVenue())) {
            return 1;
        }
        if (!dto.getEndTime().isAfter(dto.getTrainingDate())) {
            return 6;
        }
        Team team = teamMapper.selectById(dto.getTeamId());
        if (team == null) {
            return 4;
        }
        List<Long> playerIds = normalizePlayerIds(dto.getPlayerIds());
        if (playerIds.isEmpty()) {
            return 1;
        }
        if (!allPlayersBelongToTeam(dto.getTeamId(), playerIds)) {
            return 5;
        }

        Training training = dto.getId() == null ? null : trainingMapper.selectById(dto.getId());
        if (dto.getId() != null && training == null) {
            return 3;
        }
        if (training == null) {
            if (!canCreateTrainingForTeam(currentUserId, dto.getTeamId())) {
                return 2;
            }
        } else {
            if (!canManageTraining(currentUserId, training)) {
                return 2;
            }
            if (!dto.getTeamId().equals(training.getTeamId())) {
                return 5;
            }
        }

        if (training == null) {
            training = new Training();
            training.setCoachUserId(currentUserId);
            training.setStatus(TRAINING_STATUS_SCHEDULED);
        } else if (training.getCoachUserId() == null) {
            training.setCoachUserId(currentUserId);
        }
        training.setTeamId(dto.getTeamId());
        training.setTitle(dto.getTitle().trim());
        training.setTrainingDate(dto.getTrainingDate());
        training.setEndTime(dto.getEndTime());
        training.setVenue(dto.getVenue().trim());
        training.setStatus(normalizeTrainingStatus(dto.getStatus()));

        if (TRAINING_STATUS_COMPLETED.equals(training.getStatus())
                && !hasCompletePresentAttendance(training.getId(), playerIds)) {
            return 7;
        }

        if (training.getId() == null) {
            trainingMapper.insert(training);
        } else {
            trainingMapper.updateById(training);
        }

        saveOrUpdateTrainingRecord(training.getId(), dto);
        syncTrainingParticipants(training.getId(), playerIds);
        return 0;
    }

    @Override
    @Transactional
    public Integer saveAttendance(TrainingAttendanceSaveDTO dto) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (dto == null || dto.getTrainingId() == null || dto.getMembers() == null || dto.getMembers().isEmpty()) {
            return 1;
        }

        Training training = trainingMapper.selectById(dto.getTrainingId());
        if (training == null) {
            return 3;
        }
        if (!canManageAttendance(currentUserId, training)) {
            return 2;
        }

        List<TrainingAttendance> attendances = trainingAttendanceMapper.selectList(
                new LambdaQueryWrapper<TrainingAttendance>()
                        .eq(TrainingAttendance::getTrainingId, training.getId())
        );
        Set<Long> allowedPlayerIds = attendances.stream().map(TrainingAttendance::getPlayerId).collect(HashSet::new, Set::add, Set::addAll);
        for (TrainingAttendanceMemberSaveDTO item : dto.getMembers()) {
            if (item == null || item.getPlayerId() == null || !allowedPlayerIds.contains(item.getPlayerId())) {
                return 4;
            }
        }

        for (TrainingAttendanceMemberSaveDTO item : dto.getMembers()) {
            TrainingAttendance attendance = attendances.stream()
                    .filter(existing -> existing.getPlayerId().equals(item.getPlayerId()))
                    .findFirst()
                    .orElse(null);
            if (attendance == null) {
                return 4;
            }
            attendance.setAttendanceStatus(normalizeAttendanceStatus(item.getAttendanceStatus()));
            attendance.setAttendanceMinutes(normalizeAttendanceMinutes(item.getAttendanceStatus(), item.getAttendanceMinutes()));
            attendance.setRemarks(trimToNull(item.getRemarks()));
            trainingAttendanceMapper.updateById(attendance);
        }
        return 0;
    }

    private List<Training> selectVisibleTrainingEntities(Long currentUserId) {
        if (isAdmin(currentUserId)) {
            return trainingMapper.selectList(new LambdaQueryWrapper<Training>().orderByAsc(Training::getTrainingDate));
        }
        if (isCoach(currentUserId)) {
            return trainingMapper.selectList(new LambdaQueryWrapper<Training>()
                    .eq(Training::getCoachUserId, currentUserId)
                    .orderByAsc(Training::getTrainingDate));
        }

        Player selfPlayer = playerMapper.selectByUserId(currentUserId);
        if (selfPlayer == null) {
            return List.of();
        }

        List<TrainingAttendance> attendances = trainingAttendanceMapper.selectList(
                new LambdaQueryWrapper<TrainingAttendance>()
                        .eq(TrainingAttendance::getPlayerId, selfPlayer.getId())
        );
        List<Long> trainingIds = attendances.stream().map(TrainingAttendance::getTrainingId).distinct().toList();
        if (trainingIds.isEmpty()) {
            return List.of();
        }
        return trainingMapper.selectList(new LambdaQueryWrapper<Training>()
                .in(Training::getId, trainingIds)
                .orderByAsc(Training::getTrainingDate));
    }

    private boolean canViewTraining(Long userId, Training training) {
        if (userId == null || training == null) {
            return false;
        }
        if (isAdmin(userId) || canManageTraining(userId, training)) {
            return true;
        }
        Player selfPlayer = playerMapper.selectByUserId(userId);
        if (selfPlayer == null) {
            return false;
        }
        Long count = trainingAttendanceMapper.selectCount(
                new LambdaQueryWrapper<TrainingAttendance>()
                        .eq(TrainingAttendance::getTrainingId, training.getId())
                        .eq(TrainingAttendance::getPlayerId, selfPlayer.getId())
        );
        return count != null && count > 0;
    }

    private boolean canManageTraining(Long userId, Training training) {
        if (userId == null || training == null || !isCoach(userId)) {
            return false;
        }
        return userId.equals(training.getCoachUserId());
    }

    private boolean canEditTraining(Long userId, Training training) {
        return canManageTraining(userId, training) && TRAINING_STATUS_SCHEDULED.equals(normalizeTrainingStatus(training.getStatus()));
    }

    private boolean canManageAttendance(Long userId, Training training) {
        return canManageTraining(userId, training) && !TRAINING_STATUS_CANCELLED.equals(normalizeTrainingStatus(training.getStatus()));
    }

    private boolean canCreateTrainingForTeam(Long userId, Long teamId) {
        if (userId == null || teamId == null || !isCoach(userId)) {
            return false;
        }
        Integer assignmentCount = teamCoachMapper.countHeadCoachAssignment(teamId, userId);
        return assignmentCount != null && assignmentCount > 0;
    }

    private boolean canAccessTrainingPlayerPool(Long userId, Long teamId, Long trainingId) {
        if (trainingId != null) {
            Training training = trainingMapper.selectById(trainingId);
            if (training != null && teamId != null && teamId.equals(training.getTeamId()) && canManageTraining(userId, training)) {
                return true;
            }
        }
        return canCreateTrainingForTeam(userId, teamId);
    }

    private boolean isAdmin(Long userId) {
        return userId != null && roleMapper.isAdmin(userId) > 0;
    }

    private boolean isCoach(Long userId) {
        if (userId == null) {
            return false;
        }
        String systemRoleName = userMapper.getSystemRoleNameByUserId(userId);
        return systemRoleName != null && "coach".equalsIgnoreCase(systemRoleName.trim());
    }

    private TrainingCardVO toCardVO(Training training, Long currentUserId) {
        Team team = teamMapper.selectById(training.getTeamId());
        TrainingRecord trainingRecord = getTrainingRecord(training.getId());
        TrainingCardVO vo = new TrainingCardVO();
        vo.setId(training.getId());
        vo.setTeamId(training.getTeamId());
        vo.setTeamName(team == null ? "Unknown Team" : team.getName());
        vo.setTeamAgeGroup(team == null ? "" : team.getAgeGroup());
        vo.setCoachName(resolveCoachName(training.getCoachUserId()));
        vo.setTitle(training.getTitle());
        vo.setTrainingDate(formatDateTime(training.getTrainingDate()));
        vo.setEndTime(formatDateTime(training.getEndTime()));
        vo.setVenue(training.getVenue());
        vo.setFocus(trainingRecord == null ? null : trainingRecord.getFocus());
        vo.setStatus(normalizeTrainingStatus(training.getStatus()));
        vo.setParticipantCount(Math.toIntExact(trainingAttendanceMapper.selectCount(
                new LambdaQueryWrapper<TrainingAttendance>().eq(TrainingAttendance::getTrainingId, training.getId())
        )));
        vo.setCanEdit(canEditTraining(currentUserId, training));
        vo.setCanManageAttendance(canManageAttendance(currentUserId, training));
        return vo;
    }

    private TrainingTeamOptionVO toTeamOption(TeamCardVO team) {
        TrainingTeamOptionVO item = new TrainingTeamOptionVO();
        item.setId(team.getId());
        item.setName(team.getName());
        item.setAgeGroup(team.getAgeGroup());
        return item;
    }

    private TrainingPlayerOptionVO toPlayerOption(TeamPlayerOptionVO player) {
        TrainingPlayerOptionVO item = new TrainingPlayerOptionVO();
        item.setPlayerId(player.getPlayerId());
        item.setUserId(player.getUserId());
        item.setNickName(player.getNickName());
        item.setMemberCategory(player.getMemberCategory());
        item.setPosition(normalizePosition(player.getPosition()));
        return item;
    }

    private List<TrainingAttendanceVO> selectAttendanceByTrainingId(Long trainingId) {
        List<TrainingAttendance> attendances = trainingAttendanceMapper.selectList(
                new LambdaQueryWrapper<TrainingAttendance>()
                        .eq(TrainingAttendance::getTrainingId, trainingId)
                        .orderByAsc(TrainingAttendance::getId)
        );
        List<TrainingAttendanceVO> result = new ArrayList<>();
        for (TrainingAttendance attendance : attendances) {
            Player player = playerMapper.selectById(attendance.getPlayerId());
            if (player == null) {
                continue;
            }
            User user = userMapper.selectById(player.getUserId());
            if (user == null) {
                continue;
            }
            TrainingAttendanceVO item = new TrainingAttendanceVO();
            item.setAttendanceId(attendance.getId());
            item.setPlayerId(player.getId());
            item.setUserId(user.getId());
            item.setNickName(user.getNickName());
            item.setMemberCategory(user.getRole());
            item.setPosition(normalizePosition(player.getPosition()));
            item.setAttendanceStatus(normalizeAttendanceStatus(attendance.getAttendanceStatus()));
            item.setAttendanceMinutes(attendance.getAttendanceMinutes() == null ? 0 : attendance.getAttendanceMinutes());
            item.setRemarks(attendance.getRemarks());
            result.add(item);
        }
        return result;
    }

    private boolean hasCompletePresentAttendance(Long trainingId, List<Long> selectedPlayerIds) {
        if (trainingId == null) {
            return false;
        }
        List<TrainingAttendance> attendances = trainingAttendanceMapper.selectList(
                new LambdaQueryWrapper<TrainingAttendance>()
                        .eq(TrainingAttendance::getTrainingId, trainingId)
        );
        Set<Long> selectedIds = new HashSet<>(selectedPlayerIds);
        for (TrainingAttendance attendance : attendances) {
            if (!selectedIds.contains(attendance.getPlayerId())) {
                continue;
            }
            String status = normalizeAttendanceStatus(attendance.getAttendanceStatus());
            if (!ATTENDANCE_PRESENT.equals(status)) {
                continue;
            }
            Integer minutes = attendance.getAttendanceMinutes();
            String remarks = trimToNull(attendance.getRemarks());
            if (minutes == null || minutes <= 0 || remarks == null) {
                return false;
            }
        }
        return true;
    }

    private void syncTrainingParticipants(Long trainingId, List<Long> playerIds) {
        List<TrainingAttendance> existingAttendances = trainingAttendanceMapper.selectList(
                new LambdaQueryWrapper<TrainingAttendance>().eq(TrainingAttendance::getTrainingId, trainingId)
        );
        Set<Long> selectedIds = new HashSet<>(playerIds);

        for (TrainingAttendance existing : existingAttendances) {
            if (!selectedIds.contains(existing.getPlayerId())) {
                trainingAttendanceMapper.deleteById(existing.getId());
            }
        }

        Set<Long> existingIds = existingAttendances.stream().map(TrainingAttendance::getPlayerId).collect(HashSet::new, Set::add, Set::addAll);
        for (Long playerId : playerIds) {
            if (existingIds.contains(playerId)) {
                continue;
            }
            TrainingAttendance attendance = new TrainingAttendance();
            attendance.setTrainingId(trainingId);
            attendance.setPlayerId(playerId);
            attendance.setAttendanceStatus(ATTENDANCE_PLANNED);
            attendance.setAttendanceMinutes(0);
            attendance.setRemarks(null);
            trainingAttendanceMapper.insert(attendance);
        }
    }

    private boolean allPlayersBelongToTeam(Long teamId, List<Long> playerIds) {
        if (playerIds.isEmpty()) {
            return false;
        }
        for (Long playerId : playerIds) {
            Long activeTeamId = teamPlayerMapper.selectActiveTeamIdByPlayerId(playerId);
            if (!teamId.equals(activeTeamId)) {
                return false;
            }
        }
        return true;
    }

    private TrainingRecord getTrainingRecord(Long trainingId) {
        if (trainingId == null) {
            return null;
        }
        return trainingRecordMapper.selectOne(new LambdaQueryWrapper<TrainingRecord>()
                .eq(TrainingRecord::getTrainingId, trainingId)
                .last("LIMIT 1"));
    }

    private void saveOrUpdateTrainingRecord(Long trainingId, TrainingSaveDTO dto) {
        if (trainingId == null || dto == null) {
            return;
        }
        TrainingRecord record = getTrainingRecord(trainingId);
        String focus = trimToNull(dto.getFocus());
        String notes = trimToNull(dto.getNotes());
        String activities = trimToNull(dto.getActivities());
        String accidentsInjuries = trimToNull(dto.getAccidentsInjuries());
        if (record == null) {
            record = new TrainingRecord();
            record.setTrainingId(trainingId);
            record.setFocus(focus);
            record.setNotes(notes);
            record.setActivities(activities);
            record.setAccidentsInjuries(accidentsInjuries);
            trainingRecordMapper.insert(record);
            return;
        }
        record.setFocus(focus);
        record.setNotes(notes);
        record.setActivities(activities);
        record.setAccidentsInjuries(accidentsInjuries);
        trainingRecordMapper.updateById(record);
    }

    private List<Long> normalizePlayerIds(List<Long> playerIds) {
        if (playerIds == null) {
            return List.of();
        }
        return playerIds.stream().filter(Objects::nonNull).distinct().toList();
    }

    private int statusSortOrder(String status) {
        String value = normalizeTrainingStatus(status);
        if (TRAINING_STATUS_SCHEDULED.equals(value)) {
            return 0;
        }
        if (TRAINING_STATUS_COMPLETED.equals(value)) {
            return 1;
        }
        return 2;
    }

    private String normalizeTrainingStatus(String status) {
        if (TRAINING_STATUS_COMPLETED.equalsIgnoreCase(status)) {
            return TRAINING_STATUS_COMPLETED;
        }
        if (TRAINING_STATUS_CANCELLED.equalsIgnoreCase(status)) {
            return TRAINING_STATUS_CANCELLED;
        }
        return TRAINING_STATUS_SCHEDULED;
    }

    private String normalizeAttendanceStatus(String status) {
        if (ATTENDANCE_PRESENT.equalsIgnoreCase(status)) {
            return ATTENDANCE_PRESENT;
        }
        if (ATTENDANCE_ABSENT.equalsIgnoreCase(status)) {
            return ATTENDANCE_ABSENT;
        }
        if (ATTENDANCE_LATE.equalsIgnoreCase(status)) {
            return ATTENDANCE_LATE;
        }
        if (ATTENDANCE_EXCUSED.equalsIgnoreCase(status)) {
            return ATTENDANCE_EXCUSED;
        }
        return ATTENDANCE_PLANNED;
    }

    private Integer normalizeAttendanceMinutes(String status, Integer minutes) {
        String normalizedStatus = normalizeAttendanceStatus(status);
        if (ATTENDANCE_ABSENT.equals(normalizedStatus) || ATTENDANCE_PLANNED.equals(normalizedStatus)) {
            return 0;
        }
        if (minutes == null || minutes < 0) {
            return 0;
        }
        return minutes;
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

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "" : value.format(DATE_TIME_FORMATTER);
    }

    private String resolveCoachName(Long coachUserId) {
        if (coachUserId == null) {
            return "";
        }
        User user = userMapper.selectById(coachUserId);
        return user == null ? "" : user.getNickName();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
