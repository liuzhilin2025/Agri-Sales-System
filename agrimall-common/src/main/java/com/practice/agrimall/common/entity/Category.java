package com.practice.agrimall.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/1
 * @Version: v1.0.0
 * @Description:
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("sys_category")
public class Category {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 父级分类ID（0表示顶级分类）
     */
    private Long parentId = 0L;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 层级（1:一级分类 2:二级分类 3:三级分类）
     */
    private Integer level = 1;

    /**
     * 分类图标URL
     */
    private String icon;

    /**
     * 排序值（数字越小越靠前）
     */
    private Integer sort;

    /**
     * 状态（0:禁用 1:启用）
     */
    private Integer status = 1;
}
