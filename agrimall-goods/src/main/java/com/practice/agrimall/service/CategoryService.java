package com.practice.agrimall.service;

import com.practice.agrimall.model.vo.CategoryTreeRspVO;

import java.util.List;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/11
 * @Version: v1.0.0
 * @Description: 商品分类服务
 **/
public interface CategoryService {

    /**
     * 首页分类树，只返回启用状态的分类
     */
    List<CategoryTreeRspVO> getCategoryTree();

    /**
     * 查询指定分类及其所有后代的 ID（含自身）
     *
     * @param categoryId 任意层级的分类 ID
     * @return 分类 ID 列表，分类不存在时返回空列表
     */
    List<Long> getSelfAndDescendantIds(Long categoryId);
}
