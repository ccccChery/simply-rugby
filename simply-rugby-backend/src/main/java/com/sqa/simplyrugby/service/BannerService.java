package com.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqa.simplyrugby.entity.Banner;

import java.util.List;

public interface BannerService extends IService<Banner> {
    Integer addBanner(Banner banner);

    Integer deleteBanner(Long id);

    Integer updateBanner(Banner banner);

    List<Banner> getBanners();
}
