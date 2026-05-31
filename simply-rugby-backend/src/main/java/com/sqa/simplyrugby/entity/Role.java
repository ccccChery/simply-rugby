package com.sqa.simplyrugby.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 角色表
 * </p>
 *
 * @author Gemini
 * @since 2023-10-27
 */
@Data
@TableName("roles")
public class Role implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 角色ID
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 角色名称，如 管理员
     */
    private String viewName;

    /**
     * 角色标识
     */
    private String name;

    /**
     * 状态 1正常
     */
    private Integer status;

    /**
     * 数据权限: 1全部 2部门 3部门及子部门 4仅本人 5自定义
     */
    private Integer dataScope;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}