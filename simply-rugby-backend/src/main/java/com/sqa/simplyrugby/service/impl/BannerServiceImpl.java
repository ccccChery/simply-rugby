package com.sqa.simplyrugby.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqa.simplyrugby.entity.Banner;
import com.sqa.simplyrugby.mapper.BannerMapper;
import com.sqa.simplyrugby.service.BannerService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BannerServiceImpl extends ServiceImpl<BannerMapper, Banner> implements BannerService {
    @Override
    public Integer addBanner(Banner banner) {
        boolean flag = this.save(banner);
        if (flag) {
            return 0;
        }
        return 1;
    }

    @Override
    public Integer deleteBanner(Long id) {
        if (id == null) {
            return 1;
        }
        Banner banner = this.getById(id);
        if (banner == null) {
            return 2;
        }
        return this.removeById(id) ? 0 : 9;
    }

    @Override
    public Integer updateBanner(Banner banner) {
        boolean flag = this.updateById(banner);
        if (flag) {
            return 0;
        }
        return 1;
    }

    @Override
    public List<Banner> getBanners() {
        QueryWrapper<Banner> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("sort");
        return this.list(queryWrapper);
    }
}
