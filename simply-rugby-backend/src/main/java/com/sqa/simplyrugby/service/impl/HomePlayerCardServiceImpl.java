package com.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.entity.HomePlayerCard;
import com.sqa.simplyrugby.mapper.HomePlayerCardMapper;
import com.sqa.simplyrugby.mapper.RoleMapper;
import com.sqa.simplyrugby.service.HomePlayerCardService;
import com.sqa.simplyrugby.vo.HomePlayerCardPlayerOptionVO;
import com.sqa.simplyrugby.vo.HomePlayerCardPublicVO;
import com.sqa.simplyrugby.vo.HomePlayerCardVO;
import com.sqa.simplyrugby.vo.PublicHomeFixtureVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HomePlayerCardServiceImpl extends ServiceImpl<HomePlayerCardMapper, HomePlayerCard> implements HomePlayerCardService {

    @Resource
    private HomePlayerCardMapper homePlayerCardMapper;

    @Resource
    private RoleMapper roleMapper;

    @Override
    public List<HomePlayerCardVO> getManageList() {
        return homePlayerCardMapper.selectManageList();
    }

    @Override
    public List<HomePlayerCardPlayerOptionVO> getPlayerOptions() {
        return homePlayerCardMapper.selectPlayerOptions();
    }

    @Override
    public Integer addCard(HomePlayerCard card) {
        if (!isAdmin()) {
            return 2;
        }
        if (card == null || card.getPlayerId() == null || card.getSort() == null) {
            return 1;
        }
        if (this.count() >= 4) {
            return 5;
        }
        if (existsByPlayerId(card.getPlayerId(), null)) {
            return 4;
        }
        card.setCreateUser(BaseContext.getUserIdThreadLocal());
        card.setTagline(trimToNull(card.getTagline()));
        card.setActive(1);
        return this.save(card) ? 0 : 9;
    }

    @Override
    public Integer updateCard(HomePlayerCard card) {
        if (!isAdmin()) {
            return 2;
        }
        if (card == null || card.getId() == null || card.getPlayerId() == null || card.getSort() == null) {
            return 1;
        }
        HomePlayerCard exists = this.getById(card.getId());
        if (exists == null) {
            return 3;
        }
        if (existsByPlayerId(card.getPlayerId(), card.getId())) {
            return 4;
        }
        card.setCreateUser(exists.getCreateUser());
        card.setTagline(trimToNull(card.getTagline()));
        card.setActive(exists.getActive());
        return this.updateById(card) ? 0 : 9;
    }

    @Override
    public Integer deleteCard(Long id) {
        if (!isAdmin()) {
            return 2;
        }
        if (id == null) {
            return 1;
        }
        HomePlayerCard exists = this.getById(id);
        if (exists == null) {
            return 3;
        }
        return this.removeById(id) ? 0 : 9;
    }

    @Override
    public List<HomePlayerCardPublicVO> getPublicCards(Integer limit) {
        return homePlayerCardMapper.selectPublicCards(limit == null || limit <= 0 ? 4 : limit);
    }

    @Override
    public List<PublicHomeFixtureVO> getUpcomingFixtures(Integer limit) {
        return homePlayerCardMapper.selectUpcomingFixtures(limit == null || limit <= 0 ? 4 : limit);
    }

    private boolean isAdmin() {
        Long userId = BaseContext.getUserIdThreadLocal();
        Integer adminCount = roleMapper.isAdmin(userId);
        return adminCount != null && adminCount > 0;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private boolean existsByPlayerId(Long playerId, Long excludeId) {
        LambdaQueryWrapper<HomePlayerCard> queryWrapper = new LambdaQueryWrapper<HomePlayerCard>()
                .eq(HomePlayerCard::getPlayerId, playerId);
        if (excludeId != null) {
            queryWrapper.ne(HomePlayerCard::getId, excludeId);
        }
        return this.exists(queryWrapper);
    }
}
