package com.practice.agrimall.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.practice.agrimall.common.entity.Category;
import com.practice.agrimall.common.mapper.CategoryMapper;
import com.practice.agrimall.enums.CategoryStatusEnum;
import com.practice.agrimall.model.vo.CategoryTreeRspVO;
import com.practice.agrimall.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/11
 * @Version: v1.0.0
 * @Description: 商品分类服务实现
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    /** 顶级分类的 parent_id */
    private static final Long ROOT_PARENT_ID = 0L;

    /** 最大递归深度，防止脏数据形成环导致 StackOverflow */
    private static final int MAX_DEPTH = 5;

    private final CategoryMapper categoryMapper;

    @Override
    public List<CategoryTreeRspVO> getCategoryTree() {
        // 一次查全表，在内存里组装。分类总量几百条，禁止递归查库
        List<Category> all = categoryMapper.selectList(
                Wrappers.<Category>lambdaQuery()
                        .eq(Category::getStatus, CategoryStatusEnum.ENABLE.getCode())
                        .orderByAsc(Category::getSort)
                        .orderByAsc(Category::getId));

        if (all.isEmpty()) {
            return Collections.emptyList();
        }

        // parentId -> 直属子分类（父 ID 为 null 的脏数据归到根上）
        Map<Long, List<Category>> childrenMap = all.stream()
                .collect(Collectors.groupingBy( // 将流中的元素分组归类，最终生成一个 Map
                        // 即 c.getParentId()）不为 null，就返回parentId；如果为 null，就返回默认值ROOT_PARENT_ID
                        c -> Objects.requireNonNullElse(c.getParentId(), ROOT_PARENT_ID)));

        return buildTree(childrenMap, ROOT_PARENT_ID, 1);
    }

    private List<CategoryTreeRspVO> buildTree(Map<Long, List<Category>> childrenMap, Long parentId, int depth) {
        // 防止死循环（拦截脏数据）
        if (depth > MAX_DEPTH) {
            log.warn("分类层级超过 {} 层，可能存在脏数据，parentId = {}", MAX_DEPTH, parentId);
            return Collections.emptyList();
        }

        List<Category> list = childrenMap.get(parentId);
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }

        List<CategoryTreeRspVO> result = new ArrayList<>(list.size());
        // 遍历当前层级的所有子节点，利用 Builder 模式开始组装 VO
        for (Category c : list) {
            result.add(CategoryTreeRspVO.builder()
                    .id(c.getId())
                    .name(c.getName())
                    .icon(c.getIcon())
                    .level(c.getLevel())
                    .children(buildTree(childrenMap, c.getId(), depth + 1))
                    .build());
        }
        return result;
    }

    @Override
    public List<Long> getSelfAndDescendantIds(Long categoryId) {
        if (categoryId == null) {
            return Collections.emptyList();
        }

        // 只查 id / parent_id 两列，分类表很小，全量拉取比递归查询快
        List<Category> all = categoryMapper.selectList(
                Wrappers.<Category>lambdaQuery()
                        .select(Category::getId, Category::getParentId)
                        .eq(Category::getStatus, CategoryStatusEnum.ENABLE.getCode()));

        if (all.isEmpty()) {
            return Collections.emptyList();
        }

        boolean exists = all.stream().anyMatch(c -> categoryId.equals(c.getId()));
        if (!exists) {
            return Collections.emptyList();
        }

        Map<Long, List<Long>> childrenMap = all.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(
                        Category::getParentId,
                        Collectors.mapping(Category::getId, Collectors.toList())));

        List<Long> result = new ArrayList<>();
        Deque<Long> stack = new ArrayDeque<>();
        stack.push(categoryId);

        while (!stack.isEmpty()) {
            Long id = stack.pop();
            result.add(id);
            childrenMap.getOrDefault(id, Collections.emptyList()).forEach(stack::push);
        }
        return result;
    }
}
