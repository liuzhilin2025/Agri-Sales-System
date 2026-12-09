package com.practice.agrimall.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.*;

/**
 * <p>
 * 权限点表
 * </p>
 *
 * @author 沃淇淋
 * @since 2026-12-09
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("sys_permission")
public class Permission implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("parent_id")
    private Long parentId = 0L;

    @TableField("permission_name")
    private String permissionName;

    /**
     * 0目录 1菜单 2按钮
     */
    @TableField("type")
    private Integer type = 1;

    /**
     * 前端路由
     */
    @TableField("path")
    private String path;

    /**
     * 权限标识 product:add
     */
    @TableField("perms")
    private String perms;

    @TableField("icon")
    private String icon;

    @TableField("sort")
    private Integer sort = 0;

    @TableField("visible")
    private Integer visible = 1;

    @TableField("create_time")
    private LocalDateTime createTime;
}
