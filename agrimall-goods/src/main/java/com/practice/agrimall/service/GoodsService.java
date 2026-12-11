package com.practice.agrimall.service;

import com.practice.agrimall.common.model.PageRspVO;
import com.practice.agrimall.model.dto.FindGoodsListReqDTO;
import com.practice.agrimall.model.dto.GoodsAuditReqDTO;
import com.practice.agrimall.model.dto.GoodsSaveReqDTO;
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

    /**
     * 发布商品：落库即为「下架 + 待审」
     */
    void publishGoods(GoodsSaveReqDTO dto);

    /**
     * 编辑商品：编辑后强制下架并重新进入待审
     */
    void updateGoods(Long id, GoodsSaveReqDTO dto);

    /**
     * 上架：要求审核通过 + 库存 > 0 + 店铺营业中
     */
    void onSale(Long id);

    /**
     * 下架
     */
    void offSale(Long id);

    /**
     * 删除商品（逻辑删除），上架中不允许删除
     */
    void deleteGoods(Long id);

    /**
     * 管理员审核商品
     */
    void auditGoods(Long id, GoodsAuditReqDTO dto);

    /**
     * 管理员强制下架
     */
    void forceOffSale(Long id);
}
