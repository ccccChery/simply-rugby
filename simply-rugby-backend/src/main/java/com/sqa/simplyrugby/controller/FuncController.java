package com.sqa.simplyrugby.controller;
import com.sqa.simplyrugby.common.Result;
import com.sqa.simplyrugby.service.FuncService;
import com.sqa.simplyrugby.vo.MenuVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/func")
public class FuncController {
    @Autowired
    private FuncService funcService;

    @GetMapping("/getMenu")
    public Result<List<MenuVO>> getMenu() {
        return Result.success(funcService.getMenusByUserId());
    }
}
