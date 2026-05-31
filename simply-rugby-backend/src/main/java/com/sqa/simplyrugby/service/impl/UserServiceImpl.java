package com.sqa.simplyrugby.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.MD5;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.dto.UserManageDTO;
import com.sqa.simplyrugby.entity.Func;
import com.sqa.simplyrugby.entity.Player;
import com.sqa.simplyrugby.entity.User;
import com.sqa.simplyrugby.mapper.FuncMapper;
import com.sqa.simplyrugby.mapper.PlayerMapper;
import com.sqa.simplyrugby.mapper.RoleMapper;
import com.sqa.simplyrugby.mapper.UserMapper;
import com.sqa.simplyrugby.service.UserService;
import com.sqa.simplyrugby.utils.InputValidationUtil;
import com.sqa.simplyrugby.utils.JwtUtil;
import com.sqa.simplyrugby.vo.UserManageVO;
import com.sqa.simplyrugby.vo.UserProfileVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    private static final String STATUS_ACTIVE = "ACTIVE";
    private static final String STATUS_FROZEN = "FROZEN";

    @Resource
    private FuncMapper funcMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private RoleMapper roleMapper;

    @Resource
    private PlayerMapper playerMapper;

    @Override
    @Transactional
    public Integer register(User user) {
        normalizeUser(user);
        int validationStatus = validateUserFields(user, true);
        if (validationStatus != 0) {
            return validationStatus;
        }
        if (!hasValidDob(user.getDob())) {
            return 3;
        }
        if (existsByEmail(user.getEmail(), null)) {
            return 1;
        }
        if (existsBySruNumber(user.getSruNumber(), null)) {
            return 2;
        }

        applyPassword(user, user.getPassword());
        user.setRole(normalizeMemberRole(user.getRole()));
        user.setStatus(normalizeUserStatus(user.getStatus()));

        boolean flag = this.save(user);
        if (flag) {
            Long memberRoleId = roleMapper.getRoleIdByViewName("member");
            if (memberRoleId == null || user.getId() == null || userMapper.insertUserRole(user.getId(), memberRoleId) <= 0) {
                throw new IllegalStateException("Unable to assign default member role for the new user.");
            }
            return 0;
        }
        return 4;
    }

    @Override
    public String login(User user) {
        if (user == null) {
            return "4";
        }
        user.setEmail(InputValidationUtil.trimToNull(user.getEmail()));
        if (!InputValidationUtil.isValidEmail(user.getEmail())) {
            return "10";
        }
        String loginPassword = user.getPassword();
        if (InputValidationUtil.trimToNull(loginPassword) == null || InputValidationUtil.hasWhitespace(loginPassword)) {
            return "11";
        }
        String email = user.getEmail();
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("email", email);

        User dbUser = this.getOne(queryWrapper);
        if (dbUser == null) {
            return "4";
        }
        if (STATUS_FROZEN.equalsIgnoreCase(normalizeUserStatus(dbUser.getStatus()))) {
            return "9";
        }

        String password = user.getPassword();
        String salt = dbUser.getSalt();
        String newPassword = password + salt;
        String md5Password = MD5.create().digestHex(newPassword);

        if (md5Password.equals(dbUser.getPassword())) {
            List<Func> funcList = funcMapper.getFuncListByUserId(dbUser.getId());
            List<String> permissions = new ArrayList<>();
            if (funcList != null && !funcList.isEmpty()) {
                for (Func func : funcList) {
                    if (func.getFuncKey() != null && !func.getFuncKey().trim().isEmpty()) {
                        permissions.add(func.getFuncKey());
                    }
                }
            }

            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", String.valueOf(dbUser.getId()));
            claims.put("email", dbUser.getEmail());
            claims.put("nickName", dbUser.getNickName());
            claims.put("permissions", permissions);

            return JwtUtil.createJWT(claims);
        }
        return "6";
    }

    @Override
    public UserProfileVO getUserInfo() {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return null;
        }
        User user = this.getById(currentUserId);
        if (user == null) {
            return null;
        }
        return buildUserProfileVO(user);
    }

    @Override
    public IPage<UserManageVO> getUserManagePage(Integer pageNum, Integer pageSize, String keyWord) {
        Page<User> page = new Page<>(pageNum, pageSize);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (keyWord != null && !keyWord.trim().isEmpty()) {
            queryWrapper.like("nick_name", keyWord)
                    .or()
                    .like("email", keyWord)
                    .or()
                    .like("sru_number", keyWord);
        }

        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (roleMapper.isAdmin(currentUserId) == 0) {
            queryWrapper.eq("id", currentUserId);
        } else if (isAdministrativeOnlyAccount(currentUserId)) {
            queryWrapper.ne("id", currentUserId);
        }
        queryWrapper.orderByDesc("id");

        IPage<User> userPage = this.page(page, queryWrapper);
        Page<UserManageVO> voPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());

        List<UserManageVO> records = userPage.getRecords().stream()
                .map(this::buildUserManageVO)
                .toList();
        voPage.setRecords(records);
        return voPage;
    }

    @Override
    public UserManageVO getUserManageDetail(Long id) {
        if (!canAccessManagedUser(id)) {
            return null;
        }
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId != null && currentUserId.equals(id) && isAdministrativeOnlyAccount(currentUserId)) {
            return null;
        }
        User user = this.getById(id);
        if (user == null) {
            return null;
        }
        return buildUserManageVO(user);
    }

    @Override
    @Transactional
    public Integer addManagedUser(UserManageDTO userManageDTO) {
        if (!isCurrentUserAdmin()) {
            return 7;
        }
        normalizeUserManageDTO(userManageDTO);
        int validationStatus = validateManagedUserFields(userManageDTO, false);
        if (validationStatus != 0) {
            return validationStatus;
        }
        if (!hasValidDob(userManageDTO.getDob())) {
            return 8;
        }
        if (existsByEmail(userManageDTO.getEmail(), null)) {
            return 1;
        }
        if (existsBySruNumber(userManageDTO.getSruNumber(), null)) {
            return 2;
        }

        User user = new User();
        BeanUtil.copyProperties(userManageDTO, user);
        user.setRole(normalizeMemberRole(userManageDTO.getRole()));
        user.setStatus(STATUS_ACTIVE);
        applyPassword(user, userManageDTO.getPassword());

        boolean saved = this.save(user);
        if (!saved) {
            return 3;
        }
        return 0;
    }

    @Override
    @Transactional
    public Integer updateManagedUser(UserManageDTO userManageDTO) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null || userManageDTO.getId() == null) {
            return 7;
        }
        if (!currentUserId.equals(userManageDTO.getId())) {
            return 9;
        }
        normalizeUserManageDTO(userManageDTO);
        int validationStatus = validateManagedUserFields(userManageDTO, false);
        if (validationStatus != 0) {
            return validationStatus;
        }
        if (!hasValidDob(userManageDTO.getDob())) {
            return 8;
        }
        User dbUser = this.getById(userManageDTO.getId());
        if (dbUser == null) {
            return 4;
        }

        if (existsByEmail(userManageDTO.getEmail(), userManageDTO.getId())) {
            return 1;
        }
        if (existsBySruNumber(userManageDTO.getSruNumber(), userManageDTO.getId())) {
            return 2;
        }

        BeanUtil.copyProperties(userManageDTO, dbUser, "password", "salt", "role", "systemRoleId");
        if (userManageDTO.getPassword() != null && !userManageDTO.getPassword().trim().isEmpty()) {
            applyPassword(dbUser, userManageDTO.getPassword());
        }

        boolean updated = this.updateById(dbUser);
        if (!updated) {
            return 3;
        }
        syncPlayerProfile(dbUser.getId(), normalizeMemberRole(dbUser.getRole()), userManageDTO);
        return 0;
    }

    @Override
    @Transactional
    public Integer freezeManagedUser(Long id) {
        if (!isCurrentUserAdmin()) {
            return 7;
        }
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId != null && currentUserId.equals(id)) {
            return 10;
        }
        User user = this.getById(id);
        if (user == null) {
            return 4;
        }
        user.setStatus(STATUS_FROZEN);
        return this.updateById(user) ? 0 : 1;
    }

    @Override
    @Transactional
    public Integer unfreezeManagedUser(Long id) {
        if (!isCurrentUserAdmin()) {
            return 7;
        }
        User user = this.getById(id);
        if (user == null) {
            return 4;
        }
        user.setStatus(STATUS_ACTIVE);
        return this.updateById(user) ? 0 : 1;
    }

    private UserManageVO buildUserManageVO(User user) {
        UserManageVO vo = new UserManageVO();
        BeanUtil.copyProperties(user, vo);
        vo.setStatus(normalizeUserStatus(user.getStatus()));
        vo.setSystemRoleId(userMapper.getSystemRoleIdByUserId(user.getId()));
        vo.setSystemRoleName(resolveSystemRoleName(user));
        vo.setRole(normalizeMemberRole(user.getRole()));
        Player player = playerMapper.selectByUserId(user.getId());
        if (player != null) {
            BeanUtil.copyProperties(player, vo, "id", "userId");
        }
        return vo;
    }

    private boolean hasValidDob(LocalDate dob) {
        return dob != null && !dob.isAfter(LocalDate.now());
    }

    private boolean existsByEmail(String email, Long excludeId) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("email", email.trim());
        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }
        return this.exists(queryWrapper);
    }

    private boolean existsBySruNumber(String sruNumber, Long excludeId) {
        if (sruNumber == null || sruNumber.trim().isEmpty()) {
            return false;
        }
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("sru_number", sruNumber.trim());
        if (excludeId != null) {
            queryWrapper.ne("id", excludeId);
        }
        return this.exists(queryWrapper);
    }

    private UserProfileVO buildUserProfileVO(User user) {
        UserProfileVO vo = new UserProfileVO();
        BeanUtil.copyProperties(user, vo);
        vo.setRole(normalizeMemberRole(user.getRole()));
        vo.setStatus(normalizeUserStatus(user.getStatus()));
        vo.setSystemRoleName(resolveSystemRoleName(user));
        vo.setAdmin(isAdmin(user.getId()));
        return vo;
    }

    private void applyPassword(User user, String password) {
        String rawPassword = InputValidationUtil.trimToNull(password);
        if (rawPassword == null) {
            rawPassword = "123456";
        }
        String salt = (int) (Math.random() * 1000000 + 1) + "0";
        user.setSalt(salt);
        user.setPassword(MD5.create().digestHex(rawPassword + salt));
    }

    private int validateUserFields(User user, boolean passwordRequired) {
        if (user == null) {
            return 4;
        }
        if (!InputValidationUtil.isValidEmail(user.getEmail())) {
            return 11;
        }
        if (!InputValidationUtil.isValidPassword(user.getPassword(), passwordRequired)) {
            return 12;
        }
        if (!InputValidationUtil.isValidSruNumber(user.getSruNumber())) {
            return 13;
        }
        if (!InputValidationUtil.isValidPhone(user.getMobileNumber(), true)) {
            return 14;
        }
        if (!InputValidationUtil.isValidPhone(user.getTelNumber(), false)) {
            return 15;
        }
        if (!InputValidationUtil.isValidPostcode(user.getPostcode())) {
            return 16;
        }
        return 0;
    }

    private int validateManagedUserFields(UserManageDTO userManageDTO, boolean passwordRequired) {
        if (userManageDTO == null) {
            return 3;
        }
        if (!InputValidationUtil.isValidEmail(userManageDTO.getEmail())) {
            return 11;
        }
        if (!InputValidationUtil.isValidPassword(userManageDTO.getPassword(), passwordRequired)) {
            return 12;
        }
        if (!InputValidationUtil.isValidSruNumber(userManageDTO.getSruNumber())) {
            return 13;
        }
        if (!InputValidationUtil.isValidPhone(userManageDTO.getMobileNumber(), true)) {
            return 14;
        }
        if (!InputValidationUtil.isValidPhone(userManageDTO.getTelNumber(), false)) {
            return 15;
        }
        if (!InputValidationUtil.isValidPostcode(userManageDTO.getPostcode())) {
            return 16;
        }
        return 0;
    }

    private void normalizeUser(User user) {
        if (user == null) {
            return;
        }
        user.setSruNumber(InputValidationUtil.trimToNull(user.getSruNumber()));
        user.setEmail(InputValidationUtil.trimToNull(user.getEmail()));
        user.setPassword(InputValidationUtil.trimToNull(user.getPassword()));
        user.setNickName(InputValidationUtil.trimToNull(user.getNickName()));
        user.setAddress(InputValidationUtil.trimToNull(user.getAddress()));
        user.setPostcode(InputValidationUtil.trimToNull(user.getPostcode()));
        user.setTelNumber(InputValidationUtil.trimToNull(user.getTelNumber()));
        user.setMobileNumber(InputValidationUtil.trimToNull(user.getMobileNumber()));
        user.setAvatar(InputValidationUtil.trimToNull(user.getAvatar()));
    }

    private void normalizeUserManageDTO(UserManageDTO userManageDTO) {
        if (userManageDTO == null) {
            return;
        }
        userManageDTO.setSruNumber(InputValidationUtil.trimToNull(userManageDTO.getSruNumber()));
        userManageDTO.setEmail(InputValidationUtil.trimToNull(userManageDTO.getEmail()));
        userManageDTO.setPassword(InputValidationUtil.trimToNull(userManageDTO.getPassword()));
        userManageDTO.setNickName(InputValidationUtil.trimToNull(userManageDTO.getNickName()));
        userManageDTO.setAddress(InputValidationUtil.trimToNull(userManageDTO.getAddress()));
        userManageDTO.setPostcode(InputValidationUtil.trimToNull(userManageDTO.getPostcode()));
        userManageDTO.setTelNumber(InputValidationUtil.trimToNull(userManageDTO.getTelNumber()));
        userManageDTO.setMobileNumber(InputValidationUtil.trimToNull(userManageDTO.getMobileNumber()));
        userManageDTO.setAvatar(InputValidationUtil.trimToNull(userManageDTO.getAvatar()));
    }

    private String normalizeMemberRole(String role) {
        if (role == null) {
            return "Non-player";
        }
        String value = role.trim();
        if (value.isEmpty()) {
            return "Non-player";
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

    private boolean canAccessManagedUser(Long targetUserId) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        return currentUserId != null && (currentUserId.equals(targetUserId) || isAdmin(currentUserId));
    }

    private boolean isCurrentUserAdmin() {
        return isAdmin(BaseContext.getUserIdThreadLocal());
    }

    private boolean isAdmin(Long userId) {
        return userId != null && roleMapper.isAdmin(userId) > 0;
    }

    private boolean isAdministrativeOnlyAccount(Long userId) {
        if (userId == null) {
            return false;
        }
        String roleName = userMapper.getSystemRoleNameByUserId(userId);
        String normalized = roleName == null ? "" : roleName.trim().toLowerCase();
        return "member secretary".equals(normalized)
                || "membership secretary".equals(normalized)
                || "admin".equals(normalized);
    }

    private String resolveSystemRoleName(User user) {
        if (!"Non-player".equals(normalizeMemberRole(user.getRole()))) {
            return "member";
        }
        String raw = userMapper.getSystemRoleNameByUserId(user.getId());
        if (raw == null || raw.trim().isEmpty()) {
            return "member";
        }
        return normalizeSystemRoleName(raw);
    }

    private String normalizeSystemRoleName(String roleName) {
        String value = roleName == null ? "" : roleName.trim().toLowerCase();
        if (value.isEmpty()) {
            return "member";
        }
        return switch (value) {
            case "admin", "membership_secretary", "membership secretary" -> "membership secretary";
            case "fixture_secretary", "fixture secretary", "schedule_assistant", "schedule assistant" -> "schedule assistant";
            case "coach" -> "coach";
            default -> "member";
        };
    }

    private String normalizeUserStatus(String status) {
        return STATUS_FROZEN.equalsIgnoreCase(status) ? STATUS_FROZEN : STATUS_ACTIVE;
    }

    private void syncPlayerProfile(Long userId, String memberCategory, UserManageDTO userManageDTO) {
        if (!"Player".equals(memberCategory) && !"Junior Player".equals(memberCategory)) {
            return;
        }

        Player player = playerMapper.selectByUserId(userId);
        if (player == null) {
            player = new Player();
            player.setUserId(userId);
        }

        player.setPosition(userManageDTO.getPosition());
        player.setSquadGroup(userManageDTO.getSquadGroup());
        player.setMedicalConditions(userManageDTO.getMedicalConditions());
        player.setDoctorName(userManageDTO.getDoctorName());
        player.setDoctorTel(userManageDTO.getDoctorTel());
        player.setDoctorAddress(userManageDTO.getDoctorAddress());
        player.setNextOfKinName(userManageDTO.getNextOfKinName());
        player.setNextOfKinTel(userManageDTO.getNextOfKinTel());
        player.setGuardianName1(userManageDTO.getGuardianName1());
        player.setGuardianRelationship1(userManageDTO.getGuardianRelationship1());
        player.setGuardianAddress1(userManageDTO.getGuardianAddress1());
        player.setGuardianTel1(userManageDTO.getGuardianTel1());
        player.setGuardianName2(userManageDTO.getGuardianName2());
        player.setGuardianRelationship2(userManageDTO.getGuardianRelationship2());
        player.setGuardianAddress2(userManageDTO.getGuardianAddress2());
        player.setGuardianTel2(userManageDTO.getGuardianTel2());

        if (player.getId() == null) {
            this.playerMapper.insert(player);
        } else {
            this.playerMapper.updateById(player);
        }
    }
}
