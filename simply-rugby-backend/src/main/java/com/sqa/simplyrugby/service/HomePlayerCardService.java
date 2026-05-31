package com.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqa.simplyrugby.entity.HomePlayerCard;
import com.sqa.simplyrugby.vo.HomePlayerCardPlayerOptionVO;
import com.sqa.simplyrugby.vo.HomePlayerCardPublicVO;
import com.sqa.simplyrugby.vo.HomePlayerCardVO;
import com.sqa.simplyrugby.vo.PublicHomeFixtureVO;

import java.util.List;

public interface HomePlayerCardService extends IService<HomePlayerCard> {
    List<HomePlayerCardVO> getManageList();

    List<HomePlayerCardPlayerOptionVO> getPlayerOptions();

    Integer addCard(HomePlayerCard card);

    Integer updateCard(HomePlayerCard card);

    Integer deleteCard(Long id);

    List<HomePlayerCardPublicVO> getPublicCards(Integer limit);

    List<PublicHomeFixtureVO> getUpcomingFixtures(Integer limit);
}
