package com.sqa.simplyrugby.vo;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.google.common.collect.Lists;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class MenuVO {
    private Long id;

    /**
     * 父权限ID
     */
    private Long parentId;

    /**
     * 权限名称
     */
    private String name;

    /**
     * 父级名称
     */
    private String parentName;

    /**
     * 类型: 1目录 2菜单 3按钮 4接口
     */
    private Integer type;

    /**
     * 前端路径 (菜单使用)
     */
    private String path;

    /**
     * 后端接口 (权限使用)
     */
    private String api;

    /**
     * 接口方法: GET/POST/PUT/DELETE
     */
    private String method;

    /**
     * 权限标识, 如 user:view, user:add
     */
    private String funcKey;

    /**
     * 图标
     */
    private String icon;

    List<MenuVO> children = Lists.newArrayList();
}
