package com.practice.agrimall.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/11
 * @Version: v1.0.0
 * @Description: 首页分类树节点
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryTreeRspVO {

    private Long id;

    private String name;

    /** 分类图标，一级分类才有 */
    private String icon;

    /** 层级：1 一级 / 2 二级 / 3 三级 */
    private Integer level;

    /** 子分类，没有子分类时是空集合 */
    private List<CategoryTreeRspVO> children;
}
