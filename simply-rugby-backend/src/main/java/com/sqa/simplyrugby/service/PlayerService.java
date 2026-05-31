package com.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqa.simplyrugby.entity.Player;
import com.sqa.simplyrugby.vo.PlayerPublicVO;
import com.sqa.simplyrugby.vo.PlayerVO;

import java.util.List;

public interface PlayerService extends IService<Player> {

    List<PlayerPublicVO> getPublicPlayerList();

    PlayerPublicVO getPlayerProfileView(Long id);

    PlayerVO getCurrentUserProfileView();

    Integer saveOrUpdateCurrentUserProfile(Player player);

    Integer updateMyProfile(Player player);
}
