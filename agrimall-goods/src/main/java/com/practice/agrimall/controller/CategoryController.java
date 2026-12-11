package com.practice.agrimall.controller;

import com.practice.agrimall.common.aspect.ApiOperationLog;
import com.practice.agrimall.common.utils.Result;
import com.practice.agrimall.model.vo.CategoryTreeRspVO;
import com.practice.agrimall.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/11
 * @Version: v1.0.0
 * @Description:
 **/
@Slf4j
@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 首页分类树：公开接口，无需登录
     * 已在 SaTokenConfig 的 /category/** 白名单中
     */
    @GetMapping("/tree")
    @ApiOperationLog(description = "查询首页分类树")
    public Result<List<CategoryTreeRspVO>> getCategoryTree() {
        return Result.success(categoryService.getCategoryTree());
    }
}
