package com.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.entity.Player;
import com.sqa.simplyrugby.entity.User;
import com.sqa.simplyrugby.mapper.PlayerMapper;
import com.sqa.simplyrugby.mapper.UserMapper;
import com.sqa.simplyrugby.service.PlayerService;
import com.sqa.simplyrugby.utils.InputValidationUtil;
import com.sqa.simplyrugby.vo.PlayerPublicVO;
import com.sqa.simplyrugby.vo.PlayerVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlayerServiceImpl extends ServiceImpl<PlayerMapper, Player> implements PlayerService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PlayerMapper playerMapper;

    @Override
    public List<PlayerPublicVO> getPublicPlayerList() {
        return playerMapper.selectPublicPlayerVOs();
    }

    @Override
    public PlayerPublicVO getPlayerProfileView(Long id) {
        Player player = this.getById(id);
        if (player == null) {
            return null;
        }

        User user = userMapper.selectById(player.getUserId());
        if (canViewPrivateProfile(player.getUserId())) {
            return buildPrivateView(player, user);
        }
        return buildPublicView(player, user);
    }

    @Override
    public PlayerVO getCurrentUserProfileView() {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return null;
        }
        Player player = playerMapper.selectByUserId(currentUserId);
        User user = userMapper.selectById(currentUserId);
        if (user == null) {
            return null;
        }
        if (player == null) {
            PlayerVO emptyVO = new PlayerVO();
            emptyVO.setUserId(user.getId());
            emptyVO.setSruNumber(user.getSruNumber());
            emptyVO.setNickName(user.getNickName());
            emptyVO.setEmail(user.getEmail());
            emptyVO.setMobileNumber(user.getMobileNumber());
            emptyVO.setTelNumber(user.getTelNumber());
            emptyVO.setAddress(user.getAddress());
            emptyVO.setPostcode(user.getPostcode());
            return emptyVO;
        }
        return buildPrivateView(player, user);
    }

    @Override
    public Integer saveOrUpdateCurrentUserProfile(Player player) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return 1;
        }
        normalizePlayer(player);
        int validationStatus = validatePlayerFields(player);
        if (validationStatus != 0) {
            return validationStatus;
        }

        player.setUserId(currentUserId);
        Player existingPlayer = playerMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Player>()
                        .eq("user_id", currentUserId)
                        .last("limit 1")
        );

        if (existingPlayer == null) {
            player.setId(null);
            return this.save(player) ? 0 : 3;
        }

        mergePlayerUpdates(existingPlayer, player);
        return this.updateById(existingPlayer) ? 0 : 3;
    }

    @Override
    public Integer updateMyProfile(Player player) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId == null) {
            return 1;
        }
        normalizePlayer(player);
        int validationStatus = validatePlayerFields(player);
        if (validationStatus != 0) {
            return validationStatus;
        }

        Player existingPlayer;
        if (player.getId() != null) {
            existingPlayer = this.getById(player.getId());
            if (existingPlayer == null || !currentUserId.equals(existingPlayer.getUserId())) {
                return 2;
            }
        } else {
            existingPlayer = playerMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Player>()
                            .eq("user_id", currentUserId)
                            .last("limit 1")
            );
        }

        player.setUserId(currentUserId);
        if (existingPlayer == null) {
            player.setId(null);
            return this.save(player) ? 0 : 3;
        }

        mergePlayerUpdates(existingPlayer, player);
        return this.updateById(existingPlayer) ? 0 : 3;
    }

    private boolean canViewPrivateProfile(Long profileUserId) {
        Long currentUserId = BaseContext.getUserIdThreadLocal();
        if (currentUserId != null && currentUserId.equals(profileUserId)) {
            return true;
        }
        return isCoach(currentUserId) || isMembershipSecretary(currentUserId);
    }

    private PlayerPublicVO buildPublicView(Player player, User user) {
        PlayerPublicVO publicVO = new PlayerPublicVO();
        BeanUtils.copyProperties(player, publicVO);
        if (user != null) {
            publicVO.setSruNumber(user.getSruNumber());
            publicVO.setNickName(user.getNickName());
        }
        return publicVO;
    }

    private PlayerVO buildPrivateView(Player player, User user) {
        PlayerVO privateVO = new PlayerVO();
        BeanUtils.copyProperties(player, privateVO);
        if (user != null) {
            privateVO.setUserId(user.getId());
            privateVO.setSruNumber(user.getSruNumber());
            privateVO.setNickName(user.getNickName());
            privateVO.setEmail(user.getEmail());
            privateVO.setMobileNumber(user.getMobileNumber());
            privateVO.setTelNumber(user.getTelNumber());
            privateVO.setAddress(user.getAddress());
            privateVO.setPostcode(user.getPostcode());
        }
        return privateVO;
    }

    private boolean isCoach(Long userId) {
        if (userId == null) {
            return false;
        }
        String systemRoleName = userMapper.getSystemRoleNameByUserId(userId);
        return systemRoleName != null && "coach".equalsIgnoreCase(systemRoleName.trim());
    }

    private boolean isMembershipSecretary(Long userId) {
        if (userId == null) {
            return false;
        }
        String systemRoleName = userMapper.getSystemRoleNameByUserId(userId);
        return systemRoleName != null && "membership secretary".equalsIgnoreCase(systemRoleName.trim());
    }

    private void mergePlayerUpdates(Player target, Player source) {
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

    private int validatePlayerFields(Player player) {
        if (player == null) {
            return 3;
        }
        if (!InputValidationUtil.isValidPhone(player.getDoctorTel(), false)) {
            return 11;
        }
        if (!InputValidationUtil.isValidPhone(player.getNextOfKinTel(), false)) {
            return 12;
        }
        if (!InputValidationUtil.isValidPhone(player.getGuardianTel1(), false)) {
            return 13;
        }
        if (!InputValidationUtil.isValidPhone(player.getGuardianTel2(), false)) {
            return 14;
        }
        return 0;
    }

    private void normalizePlayer(Player player) {
        if (player == null) {
            return;
        }
        player.setPosition(InputValidationUtil.trimToNull(player.getPosition()));
        player.setSquadGroup(InputValidationUtil.trimToNull(player.getSquadGroup()));
        player.setMedicalConditions(InputValidationUtil.trimToNull(player.getMedicalConditions()));
        player.setDoctorName(InputValidationUtil.trimToNull(player.getDoctorName()));
        player.setDoctorTel(InputValidationUtil.trimToNull(player.getDoctorTel()));
        player.setDoctorAddress(InputValidationUtil.trimToNull(player.getDoctorAddress()));
        player.setNextOfKinName(InputValidationUtil.trimToNull(player.getNextOfKinName()));
        player.setNextOfKinTel(InputValidationUtil.trimToNull(player.getNextOfKinTel()));
        player.setGuardianName1(InputValidationUtil.trimToNull(player.getGuardianName1()));
        player.setGuardianRelationship1(InputValidationUtil.trimToNull(player.getGuardianRelationship1()));
        player.setGuardianAddress1(InputValidationUtil.trimToNull(player.getGuardianAddress1()));
        player.setGuardianTel1(InputValidationUtil.trimToNull(player.getGuardianTel1()));
        player.setGuardianName2(InputValidationUtil.trimToNull(player.getGuardianName2()));
        player.setGuardianRelationship2(InputValidationUtil.trimToNull(player.getGuardianRelationship2()));
        player.setGuardianAddress2(InputValidationUtil.trimToNull(player.getGuardianAddress2()));
        player.setGuardianTel2(InputValidationUtil.trimToNull(player.getGuardianTel2()));
    }
}
