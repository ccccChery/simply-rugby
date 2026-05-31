package com.sqa.simplyrugby.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqa.simplyrugby.entity.Func;
import com.sqa.simplyrugby.vo.MenuVO;

import java.util.List;

public interface FuncService extends IService<Func> {
    List<MenuVO> getMenusByUserId();
}
