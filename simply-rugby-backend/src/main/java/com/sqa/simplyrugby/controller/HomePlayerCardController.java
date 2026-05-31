package com.sqa.simplyrugby.controller;

import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.entity.HomePlayerCard;
import com.sqa.simplyrugby.service.HomePlayerCardService;
import com.sqa.simplyrugby.vo.HomePlayerCardPlayerOptionVO;
import com.sqa.simplyrugby.vo.HomePlayerCardVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/home-player-card")
public class HomePlayerCardController {

    @Resource
    private HomePlayerCardService homePlayerCardService;

    @GetMapping("/list")
    public Result<List<HomePlayerCardVO>> getList() {
        return Result.success(homePlayerCardService.getManageList());
    }

    @GetMapping("/options/players")
    public Result<List<HomePlayerCardPlayerOptionVO>> getPlayerOptions() {
        return Result.success(homePlayerCardService.getPlayerOptions());
    }

    @PostMapping("/add")
    public Result<Boolean> add(HomePlayerCard card) {
        Integer status = homePlayerCardService.addCard(card);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Player and sort are required.");
        }
        if (status == 2) {
            return Result.failed("Only member secretary can manage home player cards.");
        }
        if (status == 4) {
            return Result.failed("This player is already shown in the home player card list.");
        }
        if (status == 5) {
            return Result.failed("Only four home player cards can be kept in the list at the same time.");
        }
        return Result.failed("Unable to add this home player card right now.");
    }

    @PostMapping("/update")
    public Result<Boolean> update(HomePlayerCard card) {
        Integer status = homePlayerCardService.updateCard(card);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Card id, player, and sort are required.");
        }
        if (status == 2) {
            return Result.failed("Only member secretary can manage home player cards.");
        }
        if (status == 3) {
            return Result.failed("Home player card not found.");
        }
        if (status == 4) {
            return Result.failed("This player is already shown in the home player card list.");
        }
        return Result.failed("Unable to update this home player card right now.");
    }

    @PostMapping("/delete")
    public Result<Boolean> delete(@RequestParam Long id) {
        Integer status = homePlayerCardService.deleteCard(id);
        if (status == 0) {
            return Result.success();
        }
        if (status == 1) {
            return Result.failed("Card id is required.");
        }
        if (status == 2) {
            return Result.failed("Only member secretary can manage home player cards.");
        }
        if (status == 3) {
            return Result.failed("Home player card not found.");
        }
        return Result.failed("Unable to delete this home player card right now.");
    }
}
