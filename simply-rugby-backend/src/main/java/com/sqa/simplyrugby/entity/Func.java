package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import java.util.List;

/**
 * <p>
 * 权限/菜单表
 * </p>
 *
 * @author Gemini
 * @since 2023-10-27
 */
@Data
@TableName("funcs")
public class Func implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 权限ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID) // 如果数据库是自增，请改为 IdType.AUTO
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

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT) // 插入时自动填充
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE) // 插入和更新时自动填充
    private LocalDateTime updatedAt;

    /**
     * 子菜单列表 (数据库中不存在该字段)
     */
    @TableField(exist = false)
    private List<Func> children;
}
