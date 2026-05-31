package com.sqa.simplyrugby.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.sqa.simplyrugby.common.BaseContext;
import com.sqa.simplyrugby.entity.Func;
import com.sqa.simplyrugby.mapper.FuncMapper;
import com.sqa.simplyrugby.service.FuncService;
import com.sqa.simplyrugby.vo.MenuVO;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class FuncServiceImpl extends ServiceImpl<FuncMapper, Func> implements FuncService {

    @Resource
    private FuncMapper funcMapper;

    @Override
    public List<MenuVO> getMenusByUserId() {
        Long userId = BaseContext.getUserIdThreadLocal();
        List<Func> funcList = funcMapper.getFuncListByUserId(userId);
        return buildTree(funcList, 0L, "");
    }

    private List<MenuVO> buildTree(List<Func> menuList, Long parentId, String parentName) {
        List<MenuVO> menuVOList = Lists.newArrayList();
        for (Func func : menuList) {
            if(Objects.equals(func.getParentId(), parentId)) {
                MenuVO menuVO = new MenuVO();
                BeanUtil.copyProperties(func, menuVO);
                menuVO.setParentName(parentName);
                menuVO.setChildren(buildTree(menuList, func.getId(), func.getName()));
                menuVOList.add(menuVO);
            }
        }
        return menuVOList;
    }
}
