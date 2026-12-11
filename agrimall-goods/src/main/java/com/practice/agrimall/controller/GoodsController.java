package com.practice.agrimall.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.practice.agrimall.common.aspect.ApiOperationLog;
import com.practice.agrimall.common.model.PageRspVO;
import com.practice.agrimall.common.utils.Result;
import com.practice.agrimall.model.dto.FindGoodsListReqDTO;
import com.practice.agrimall.model.dto.GoodsSaveReqDTO;
import com.practice.agrimall.model.vo.FindGoodsDetailRspVO;
import com.practice.agrimall.model.vo.FindGoodsListRspVO;
import com.practice.agrimall.service.GoodsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/1
 * @Version: v1.0.0
 * @Description:
 **/
@RestController
@RequiredArgsConstructor
@Slf4j
public class GoodsController {

    private final GoodsService goodsService;

    /**
     * 商城公开列表：所有人可见（含未登录），仅上架 + 审核通过
     */
    @GetMapping("/goods/list")
    @ApiOperationLog(description = "查询公开商品列表")
    public Result<PageRspVO<FindGoodsListRspVO>> list(@Valid FindGoodsListReqDTO reqDTO) {
        return Result.success(goodsService.findGoodsList(reqDTO));
    }

    /**
     * 商品详情：所有人可见，公开商品 + 自己店铺商品（任意状态）
     */
    @GetMapping("/goods/{goodsId}")
    @ApiOperationLog(description = "查询商品详情")
    public Result<FindGoodsDetailRspVO> detail(@PathVariable Long goodsId) {
        return Result.success(goodsService.findGoodsDetail(goodsId));
    }

    /**
     * 我的商品管理：仅农户，只看自己店铺的商品（含下架/待审），其他身份 403
     */
    @GetMapping("/seller/goods/list")
    @SaCheckPermission("goods:mine:list")
    @ApiOperationLog(description = "查询我的商品列表")
    public Result<PageRspVO<FindGoodsListRspVO>> sellerList(@Valid FindGoodsListReqDTO reqDTO) {
        return Result.success(goodsService.findSellerGoodsList(reqDTO));
    }

    /**
     * 平台商品管理：仅管理员，全部商品，其他身份 403
     */
    @GetMapping("/admin/goods/list")
    @SaCheckPermission("goods:admin:list")
    @ApiOperationLog(description = "查询平台商品列表")
    public Result<PageRspVO<FindGoodsListRspVO>> adminList(@Valid FindGoodsListReqDTO reqDTO) {
        return Result.success(goodsService.findAdminGoodsList(reqDTO));
    }

    /**
     * 发布商品：落库即为下库 + 待审
     */
    @PostMapping("/seller/goods")
    @SaCheckPermission("goods:mine:add")
    @ApiOperationLog(description = "农户发布商品")
    public Result<Void> publish(@Valid @RequestBody GoodsSaveReqDTO dto) {
        goodsService.publishGoods(dto);
        return Result.success();
    }

    /**
     * 编辑商品：会强制下架并重新进入待审
     */
    @PutMapping("/seller/goods/{id}")
    @SaCheckPermission("goods:mine:edit")
    @ApiOperationLog(description = "农户编辑商品")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody GoodsSaveReqDTO dto) {
        goodsService.updateGoods(id, dto);
        return Result.success();
    }
}
