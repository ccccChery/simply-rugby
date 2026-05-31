package com.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.dto.SystemRoleChangeRequestApplyDTO;
import com.sqa.simplyrugby.entity.SystemRoleChangeRequest;
import com.sqa.simplyrugby.entity.User;
import com.sqa.simplyrugby.mapper.RoleMapper;
import com.sqa.simplyrugby.mapper.MembershipChangeRequestMapper;
import com.sqa.simplyrugby.mapper.SystemRoleChangeRequestMapper;
import com.sqa.simplyrugby.mapper.UserMapper;
import com.sqa.simplyrugby.service.SystemRoleChangeRequestService;
import com.sqa.simplyrugby.vo.SystemRoleChangeRequestVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class SystemRoleChangeRequestServiceImpl extends ServiceImpl<SystemRoleChangeRequestMapper, SystemRoleChangeRequest>
        implements SystemRoleChangeRequestService {

    private static final String STATUS_PENDING = "PENDING";
    private static final String STATUS_APPROVED = "APPROVED";
    private static final String STATUS_REJECTED = "REJECTED";
    private static final Set<String> ALLOWED_SYSTEM_ROLES = Set.of("member", "member secretary", "schedule assistant", "coach");

    @Resource
    private UserMapper userMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private MembershipChangeRequestMapper membershipChangeRequestMapper;

    @Override
    @Transactional
    public Integer apply(SystemRoleChangeRequestApplyDTO dto) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return 1;
        }

        User user = userMapper.selectById(currentUserId);
        if (user == null) {
            return 2;
        }

        String targetRole = normalizeSystemRoleName(dto.getTargetSystemRole());
        if (targetRole == null) {
            return 3;
        }

        String currentRole = resolveCurrentSystemRoleName(currentUserId);
        if (targetRole.equals(currentRole)) {
            return 4;
        }
        if (baseMapper.countPendingByUserId(currentUserId) > 0) {
            return 5;
        }
        if (membershipChangeRequestMapper.countPendingByUserId(currentUserId) > 0) {
            return 5;
        }

        String memberCategoryContext = normalizeMemberCategory(dto.getMemberCategoryContext());
        if (!"Non-player".equals(memberCategoryContext)
                || !"Non-player".equals(normalizeMemberCategory(user.getRole()))) {
            return 8;
        }

        SystemRoleChangeRequest request = new SystemRoleChangeRequest();
        request.setUserId(currentUserId);
        request.setCurrentRoleName(currentRole);
        request.setTargetRoleName(targetRole);
        request.setMemberCategoryContext(memberCategoryContext);
        request.setStatus(STATUS_PENDING);
        request.setReason(trimToNull(dto.getReason()));
        request.setRequestedAt(LocalDateTime.now());

        return this.save(request) ? 0 : 6;
    }

    @Override
    @Transactional
    public Integer approve(Long id, String reviewNote) {
        if (!isCurrentUserAdmin()) {
            return 7;
        }

        SystemRoleChangeRequest request = this.getById(id);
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
        if (!"Non-player".equals(normalizeMemberCategory(user.getRole()))) {
            return 8;
        }

        Long targetRoleId = roleMapper.getRoleIdByViewName(request.getTargetRoleName());
        if (targetRoleId == null) {
            return 6;
        }

        userMapper.deleteUserRoles(user.getId());
        if (userMapper.insertUserRole(user.getId(), targetRoleId) <= 0) {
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

        SystemRoleChangeRequest request = this.getById(id);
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
    public List<SystemRoleChangeRequestVO> getPendingRequests() {
        if (!isCurrentUserAdmin()) {
            return List.of();
        }
        return baseMapper.selectPendingRequests();
    }

    @Override
    public List<SystemRoleChangeRequestVO> getMyRequests() {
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

    private String resolveCurrentSystemRoleName(Long userId) {
        String raw = userMapper.getSystemRoleNameByUserId(userId);
        return normalizeSystemRoleName(raw);
    }

    private String normalizeSystemRoleName(String roleName) {
        String value = roleName == null ? "" : roleName.trim().toLowerCase();
        if (value.isEmpty()) {
            value = "member";
        }
        if (value.equals("admin") || value.equals("membership_secretary")) {
            value = "member secretary";
        } else if (value.equals("schedule_assistant") || value.equals("fixture secretary") || value.equals("fixture_secretary")) {
            value = "schedule assistant";
        }
        return ALLOWED_SYSTEM_ROLES.contains(value) ? value : null;
    }

    private String normalizeMemberCategory(String role) {
        if (role == null) {
            return null;
        }
        String value = role.trim();
        if (value.isEmpty()) {
            return null;
        }
        if ("non-playing".equalsIgnoreCase(value) || "non player".equalsIgnoreCase(value)) {
            return "Non-player";
        }
        if ("player".equalsIgnoreCase(value) || "playing (senior)".equalsIgnoreCase(value)) {
            return "Player";
        }
        if ("junior player".equalsIgnoreCase(value) || "junior-player".equalsIgnoreCase(value)
                || "playing (youth)".equalsIgnoreCase(value)) {
            return "Junior Player";
        }
        return value;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
