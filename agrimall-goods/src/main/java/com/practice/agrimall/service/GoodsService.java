package com.practice.agrimall.service;

import com.practice.agrimall.common.model.PageRspVO;
import com.practice.agrimall.model.dto.FindGoodsListReqDTO;
import com.practice.agrimall.model.vo.FindGoodsDetailRspVO;
import com.practice.agrimall.model.vo.FindGoodsListRspVO;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/1
 * @Version: v1.0.0
 * @Description: 商品模块业务
 **/
public interface GoodsService {

    /**
     * 商城公开商品列表：仅上架 + 审核通过，所有人可见
     */
    PageRspVO<FindGoodsListRspVO> findGoodsList(FindGoodsListReqDTO reqDTO);

    /**
     * 我的商品列表：仅农户，只看自己店铺的商品（含下架/待审）
     */
    PageRspVO<FindGoodsListRspVO> findSellerGoodsList(FindGoodsListReqDTO reqDTO);

    /**
     * 平台商品列表：仅管理员，全部商品
     */
    PageRspVO<FindGoodsListRspVO> findAdminGoodsList(FindGoodsListReqDTO reqDTO);

    /**
     * 商品详情：公开商品 + 自己店铺的商品（任意状态）
     *
     * @param goodsId 商品ID
     */
    FindGoodsDetailRspVO findGoodsDetail(Long goodsId);
}
