package com.sqa.simplyrugby.controller;

import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.service.BannerService;
import com.sqa.simplyrugby.service.HomePlayerCardService;
import com.sqa.simplyrugby.vo.PublicHomeOverviewVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public/home")
public class PublicHomeController {

    @Resource
    private BannerService bannerService;

    @Resource
    private HomePlayerCardService homePlayerCardService;

    @GetMapping("/overview")
    public Result<PublicHomeOverviewVO> getOverview() {
        PublicHomeOverviewVO overview = new PublicHomeOverviewVO();
        overview.setBanners(bannerService.getBanners());
        overview.setPlayerCards(homePlayerCardService.getPublicCards(4));
        overview.setUpcomingFixtures(homePlayerCardService.getUpcomingFixtures(4));
        return Result.success(overview);
    }
}
