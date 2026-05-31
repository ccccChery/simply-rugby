package com.sqa.simplyrugby.controller;

import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.entity.Banner;
import com.sqa.simplyrugby.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @PostMapping("/add")
    public Result<Boolean> add(Banner banner) {
        Integer status = bannerService.addBanner(banner);
        if (status == 0) {
            return Result.success();
        }
        return Result.failed();
    }

    @PostMapping("/delete")
    public Result<Boolean> delete(@RequestParam Long id) {
        Integer status = bannerService.deleteBanner(id);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Banner id is required.");
        }
        if (status == 2) {
            return Result.failed("Banner not found.");
        }
        return Result.failed("Unable to delete this banner right now.");
    }

    @PostMapping("/update")
    public Result<Boolean> update(Banner banner) {
        Integer status = bannerService.updateBanner(banner);
        if (status == 0) {
            return Result.success();
        }
        return Result.failed();
    }

    @GetMapping("/getList")
    public Result<List<Banner>> getList() {
        return Result.success(bannerService.getBanners());
    }
}
