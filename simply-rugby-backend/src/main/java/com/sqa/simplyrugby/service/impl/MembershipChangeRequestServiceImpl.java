package com.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.dto.MembershipChangeRequestApplyDTO;
import com.sqa.simplyrugby.entity.MembershipChangeRequest;
import com.sqa.simplyrugby.entity.Player;
import com.sqa.simplyrugby.entity.User;
import com.sqa.simplyrugby.mapper.MembershipChangeRequestMapper;
import com.sqa.simplyrugby.mapper.PlayerMapper;
import com.sqa.simplyrugby.mapper.RoleMapper;
import com.sqa.simplyrugby.mapper.SystemRoleChangeRequestMapper;
import com.sqa.simplyrugby.mapper.UserMapper;
import com.sqa.simplyrugby.service.MembershipChangeRequestService;
import com.sqa.simplyrugby.vo.MembershipChangeRequestVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.Set;

@Service
public class MembershipChangeRequestServiceImpl extends ServiceImpl<MembershipChangeRequestMapper, MembershipChangeRequest>
        implements MembershipChangeRequestService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APPROVED = "APPROVED";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final Set<String> ALLOWED_MEMBER_ROLES = Set.of("Non-player", "Player", "Junior Player");

    @Resource
    private UserMapper userMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private PlayerMapper playerMapper;

    @Resource
    private SystemRoleChangeRequestMapper systemRoleChangeRequestMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Override
    @Transactional
    public Integer apply(MembershipChangeRequestApplyDTO dto) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return 1;
        }

        User user = userMapper.selectById(currentUserId);
        if (user == null) {
            return 2;
        }

        String currentRole = normalizeMemberRole(user.getRole());
        String targetRole = normalizeMemberRole(dto.getTargetRole());
        if (targetRole == null) {
            return 3;
        }
        if (!hasValidDob(user.getDob())) {
            return 12;
        }
        if (targetRole.equals(currentRole)) {
            return 4;
        }
        if ("Junior Player".equals(targetRole)) {
            if (!"Non-player".equals(currentRole)) {
                return 10;
            }
            if (!isUnder18(user)) {
                return 11;
            }
        }
        if ("Junior Player".equals(currentRole) && "Player".equals(targetRole) && !isAdult(user)) {
            return 9;
        }
        if (baseMapper.countPendingByUserId(currentUserId) > 0) {
            return 5;
        }
        if (systemRoleChangeRequestMapper.countPendingByUserId(currentUserId) > 0) {
            return 5;
        }
        if (!validateRequestPayload(targetRole, dto.getRequestPayload())) {
            return 8;
        }

        MembershipChangeRequest request = new MembershipChangeRequest();
        request.setUserId(currentUserId);
        request.setCurrentRole(currentRole);
        request.setTargetRole(targetRole);
        request.setStatus(STATUS_PENDING);
        request.setReason(trimToNull(dto.getReason()));
        request.setRequestPayload(trimToNull(dto.getRequestPayload()));
        request.setRequestedAt(LocalDateTime.now());

        return this.save(request) ? 0 : 6;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer approve(Long id, String reviewNote) {
        if (!isCurrentUserAdmin()) {
            return 7;
        }

        MembershipChangeRequest request = this.getById(id);
        if (request == null) {
            return 1;
        }
        if (!STATUS_PENDING.equals(request.getStatus())) {
            return 2;
        }

        User user = userMapper.selectById(request.getUserId());
        if (user == null) {
            return 3;
        }

        String requestPayload = trimToNull(request.getRequestPayload());
        if (requestPayload != null) {
            try {
                Player player = objectMapper.readValue(requestPayload, Player.class);
                player.setUserId(user.getId());

                Player existingPlayer = playerMapper.selectOne(
                        new QueryWrapper<Player>().eq("user_id", user.getId()).last("limit 1")
                );
                if (existingPlayer == null) {
                    player.setId(null);
                    if (playerMapper.insert(player) <= 0) {
                        return 6;
                    }
                } else {
                    mergePlayerPayload(existingPlayer, player);
                    if (playerMapper.updateById(existingPlayer) <= 0) {
                        return 6;
                    }
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to persist player payload.", e);
            }
        }

        user.setRole(request.getTargetRole());
        if (userMapper.updateById(user) <= 0) {
            return 6;
        }
        if (!"Non-player".equals(request.getTargetRole()) && !assignSystemRole(user.getId(), "member")) {
            return 6;
        }

        request.setStatus(STATUS_APPROVED);
        request.setReviewNote(trimToNull(reviewNote));
        request.setReviewedBy(BaseContext.getUserIdThreadLocal());
        request.setReviewedAt(LocalDateTime.now());
        return this.updateById(request) ? 0 : 6;
    }

    @Override
    @Transactional
    public Integer reject(Long id, String reviewNote) {
        if (!isCurrentUserAdmin()) {
            return 7;
        }

        MembershipChangeRequest request = this.getById(id);
        if (request == null) {
            return 1;
        }
        if (!STATUS_PENDING.equals(request.getStatus())) {
            return 2;
        }

        request.setStatus(STATUS_REJECTED);
        request.setReviewNote(trimToNull(reviewNote));
        request.setReviewedBy(BaseContext.getUserIdThreadLocal());
        request.setReviewedAt(LocalDateTime.now());
        return this.updateById(request) ? 0 : 6;
    }

    @Override
    public List<MembershipChangeRequestVO> getPendingRequests() {
        if (!isCurrentUserAdmin()) {
            return List.of();
        }
        return baseMapper.selectPendingRequests();
    }

    @Override
    public List<MembershipChangeRequestVO> getMyRequests() {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return List.of();
        }
        return baseMapper.selectRequestsByUserId(currentUserId);
    }

    private boolean isCurrentUserAdmin() {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        return currentUserId != null && roleMapper.isAdmin(currentUserId) > 0;
    }

    private String normalizeMemberRole(String role) {
        if (role == null) {
            return null;
        }
        String value = role.trim();
        if (value.isEmpty()) {
            return null;
        }
        if ("non-playing".equalsIgnoreCase(value) || "non player".equalsIgnoreCase(value)) {
            value = "Non-player";
        } else if ("player".equalsIgnoreCase(value) || "playing (senior)".equalsIgnoreCase(value)) {
            value = "Player";
        } else if ("junior player".equalsIgnoreCase(value) || "junior-player".equalsIgnoreCase(value)
                || "playing (youth)".equalsIgnoreCase(value)) {
            value = "Junior Player";
        }
        return ALLOWED_MEMBER_ROLES.contains(value) ? value : null;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void mergePlayerPayload(Player target, Player source) {
        target.setUserId(source.getUserId());
        if (source.getPosition() != null) {
            target.setPosition(source.getPosition());
        }
        if (source.getSquadGroup() != null) {
            target.setSquadGroup(source.getSquadGroup());
        }
        if (source.getMedicalConditions() != null) {
            target.setMedicalConditions(source.getMedicalConditions());
        }
        if (source.getDoctorName() != null) {
            target.setDoctorName(source.getDoctorName());
        }
        if (source.getDoctorTel() != null) {
            target.setDoctorTel(source.getDoctorTel());
        }
        if (source.getDoctorAddress() != null) {
            target.setDoctorAddress(source.getDoctorAddress());
        }
        if (source.getNextOfKinName() != null) {
            target.setNextOfKinName(source.getNextOfKinName());
        }
        if (source.getNextOfKinTel() != null) {
            target.setNextOfKinTel(source.getNextOfKinTel());
        }
        if (source.getGuardianName1() != null) {
            target.setGuardianName1(source.getGuardianName1());
        }
        if (source.getGuardianRelationship1() != null) {
            target.setGuardianRelationship1(source.getGuardianRelationship1());
        }
        if (source.getGuardianAddress1() != null) {
            target.setGuardianAddress1(source.getGuardianAddress1());
        }
        if (source.getGuardianTel1() != null) {
            target.setGuardianTel1(source.getGuardianTel1());
        }
        if (source.getGuardianName2() != null) {
            target.setGuardianName2(source.getGuardianName2());
        }
        if (source.getGuardianRelationship2() != null) {
            target.setGuardianRelationship2(source.getGuardianRelationship2());
        }
        if (source.getGuardianAddress2() != null) {
            target.setGuardianAddress2(source.getGuardianAddress2());
        }
        if (source.getGuardianTel2() != null) {
            target.setGuardianTel2(source.getGuardianTel2());
        }
    }

    private boolean validateRequestPayload(String targetRole, String requestPayload) {
        if ("Non-player".equals(targetRole)) {
            return true;
        }

        String payloadText = trimToNull(requestPayload);
        if (payloadText == null) {
            return false;
        }

        try {
            Player payload = objectMapper.readValue(payloadText, Player.class);
            if (!hasText(payload.getPosition())
                    || !hasText(payload.getMedicalConditions())
                    || !hasText(payload.getDoctorName())
                    || !hasText(payload.getDoctorTel())
                    || !hasText(payload.getDoctorAddress())
                    || !hasText(payload.getNextOfKinName())
                    || !hasText(payload.getNextOfKinTel())) {
                return false;
            }

            if ("Junior Player".equals(targetRole)) {
                return hasText(payload.getGuardianName1())
                        && hasText(payload.getGuardianRelationship1())
                        && hasText(payload.getGuardianAddress1())
                        && hasText(payload.getGuardianTel1())
                        && hasText(payload.getGuardianName2())
                        && hasText(payload.getGuardianRelationship2())
                        && hasText(payload.getGuardianAddress2())
                        && hasText(payload.getGuardianTel2());
            }

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private boolean isAdult(User user) {
        if (user == null || !hasValidDob(user.getDob())) {
            return false;
        }
        return Period.between(user.getDob(), LocalDate.now()).getYears() >= 18;
    }

    private boolean isUnder18(User user) {
        if (user == null || !hasValidDob(user.getDob())) {
            return false;
        }
        return Period.between(user.getDob(), LocalDate.now()).getYears() < 18;
    }

    private boolean hasValidDob(LocalDate dob) {
        return dob != null && !dob.isAfter(LocalDate.now());
    }

    private boolean assignSystemRole(Long userId, String viewName) {
        Long roleId = roleMapper.getRoleIdByViewName(viewName);
        if (userId == null || roleId == null) {
            return false;
        }
        userMapper.deleteUserRoles(userId);
        return userMapper.insertUserRole(userId, roleId) > 0;
    }
}
