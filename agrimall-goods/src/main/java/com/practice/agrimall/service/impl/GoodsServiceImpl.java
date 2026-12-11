package com.practice.agrimall.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.practice.agrimall.common.entity.Category;
import com.practice.agrimall.common.entity.Goods;
import com.practice.agrimall.common.entity.Shop;
import com.practice.agrimall.common.enums.ResultCodeEnum;
import com.practice.agrimall.common.enums.ShopStatusEnum;
import com.practice.agrimall.common.exception.BizException;
import com.practice.agrimall.common.mapper.CategoryMapper;
import com.practice.agrimall.common.mapper.GoodsMapper;
import com.practice.agrimall.common.mapper.ShopMapper;
import com.practice.agrimall.common.model.PageRspVO;
import com.practice.agrimall.common.enums.AuditStatusEnum;
import com.practice.agrimall.enums.CategoryStatusEnum;
import com.practice.agrimall.enums.GoodsSortEnum;
import com.practice.agrimall.enums.GoodsStatusEnum;
import com.practice.agrimall.model.dto.FindGoodsListReqDTO;
import com.practice.agrimall.model.dto.GoodsSaveReqDTO;
import com.practice.agrimall.model.vo.FindGoodsDetailRspVO;
import com.practice.agrimall.model.vo.FindGoodsListRspVO;
import com.practice.agrimall.service.CategoryService;
import com.practice.agrimall.service.GoodsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/1
 * @Version: v1.0.0
 * @Description:
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsServiceImpl implements GoodsService {

    /** 列表数据范围：PUBLIC=商城公开，MINE=我的商品，ALL=平台全部 */
    private enum ListScope { PUBLIC, MINE, ALL }

    private final GoodsMapper goodsMapper;
    private final ShopMapper shopMapper;
    private final CategoryMapper categoryMapper;
    private final CategoryService categoryService;

    @Override
    public PageRspVO<FindGoodsListRspVO> findGoodsList(FindGoodsListReqDTO reqDTO) {
        return queryGoodsList(reqDTO, ListScope.PUBLIC);
    }

    @Override
    public PageRspVO<FindGoodsListRspVO> findSellerGoodsList(FindGoodsListReqDTO reqDTO) {
        return queryGoodsList(reqDTO, ListScope.MINE);
    }

    @Override
    public PageRspVO<FindGoodsListRspVO> findAdminGoodsList(FindGoodsListReqDTO reqDTO) {
        return queryGoodsList(reqDTO, ListScope.ALL);
    }


    /**
     * 商品列表查询，三条列表路径共用，但数据范围由 scope 显式指定
     */
    private PageRspVO<FindGoodsListRspVO> queryGoodsList(FindGoodsListReqDTO reqDTO, ListScope scope) {
        validatePriceRange(reqDTO);

        String keyword = StringUtils.hasText(reqDTO.getKeyword()) ? reqDTO.getKeyword().trim() : null;
        String origin = StringUtils.hasText(reqDTO.getOrigin()) ? reqDTO.getOrigin().trim() : null;

        GoodsSortEnum sortEnum = GoodsSortEnum.getByCode(reqDTO.getSort());

        LambdaQueryWrapper<Goods> wq = Wrappers.<Goods>lambdaQuery()
                // 列表只查需要的列，detail 等大字段不加载
                // 新增列表字段时，必须同步在这里补上，否则 VO 会立刻拿到 null
                .select(
                        Goods::getId,
                        Goods::getGoodsName,
                        Goods::getSubtitle,
                        Goods::getCover,
                        Goods::getPrice,
                        Goods::getOriginPrice,
                        Goods::getOrigin,
                        Goods::getUnit,
                        Goods::getSales,
                        Goods::getStock,
                        Goods::getCategoryId,
                        Goods::getShopId,
                        Goods::getStatus,
                        Goods::getAuditStatus,
                        Goods::getCreateTime
                )
                // 可选筛选
                .eq(reqDTO.getShopId() != null, Goods::getShopId, reqDTO.getShopId())

                // keyword：商品名 OR 副标题
                // 转义 + ESCAPE '!' 必须成对出现，否则 % 和 _ 会被当成通配符打穿查询
                .and(StringUtils.hasText(keyword), w -> w
                        .apply("goods_name LIKE CONCAT('%', {0}, '%') ESCAPE '!'", escapeLike(keyword))
                        .or()
                        .apply("subtitle LIKE CONCAT('%', {0}, '%') ESCAPE '!'", escapeLike(keyword)))

                .apply(StringUtils.hasText(origin),
                        "origin LIKE CONCAT('%', {0}, '%') ESCAPE '!'", escapeLike(origin))
                .ge(reqDTO.getMinPrice() != null, Goods::getPrice, reqDTO.getMinPrice())
                .le(reqDTO.getMaxPrice() != null, Goods::getPrice, reqDTO.getMaxPrice());

        // 分类筛选：点一级/二级分类要能查到其下所有子分类的商品
        if (reqDTO.getCategoryId() != null) {
            List<Long> categoryIds = categoryService.getSelfAndDescendantIds(reqDTO.getCategoryId());
            if (categoryIds.isEmpty()) {
                // 分类不存在或已禁用，直接返回空页，不能跳过条件（会造成全站商品泄露）
                return PageRspVO.of(new Page<FindGoodsListRspVO>(
                        reqDTO.safePageNum(), reqDTO.safePageSize()));
            }
            wq.in(Goods::getCategoryId, categoryIds);
        }


        switch (scope) {
            case PUBLIC -> wq.eq(Goods::getStatus, GoodsStatusEnum.ON_SALE.getCode())
                            .eq(Goods::getAuditStatus, AuditStatusEnum.APPROVED.getCode());

            case ALL -> { /* 管理员不加条件，看全部 */ }

            case MINE -> {
                List<Long> shopIds = currentShopIds(StpUtil.getLoginIdAsLong());
                if (shopIds.isEmpty()) {
                    // 没有店铺必须返回空页，不能跳过条件——
                    // 跳过条件 = 返回全站商品，这是最容易出的越权 bug
                    return PageRspVO.of(new Page<FindGoodsListRspVO>(
                            reqDTO.safePageNum(), reqDTO.safePageSize()));
                }
                wq.in(Goods::getShopId, shopIds);
            }
        }

        sortEnum.apply(wq);

        Page<Goods> page = goodsMapper.selectPage(
                new Page<>(reqDTO.safePageNum(), reqDTO.safePageSize()), wq);

        IPage<FindGoodsListRspVO> voPage = page.convert(this::toVO);
        fillShopName(voPage.getRecords());

        return PageRspVO.of(voPage);
    }

    /**
     * LIKE 转义：用 ! 作转义字符，避免反斜杠在 Java 字符串和 SQL 里的双重转义。
     * 顺序不能变：先转义转义字符本身，再转义 % 和 _。
     * 必须配合 SQL 中的 ESCAPE '!' 使用，单独转义不起作用。
     */
    private static String escapeLike(String value) {
        if (value == null) {
            return null;
        }
        return value.replace("!", "!!")
                    .replace("%", "!%")
                    .replace("_", "!_");
    }

    private List<Long> currentShopIds(Long userId) {
        return shopMapper.selectList(
                Wrappers.<Shop>lambdaQuery()
                        .select(Shop::getId)
                        .eq(Shop::getUserId, userId))
                .stream()
                .map(Shop::getId)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * 详情可见范围：只给详情接口使用，不要挂到任何列表接口。
     * 管理员 -> 全部；农户 -> 公开 OR 自己店铺（任意状态）；其他/未登录 -> 仅公开。
     * 列表需要单一范围，详情需要并集，两者语义不同，故与方法分离。
     */
    private void applyDetailScope(LambdaQueryWrapper<Goods> wq, Long loginUserId) {
        if (loginUserId != null && StpUtil.hasPermission("goods:admin:list")) {
            return;
        }

        boolean isFarmer = loginUserId != null && StpUtil.hasRole("farmer");

        wq.and(scope -> {
            // 公开商品
            scope.eq(Goods::getStatus, GoodsStatusEnum.ON_SALE.getCode())
                    .eq(Goods::getAuditStatus, AuditStatusEnum.APPROVED.getCode());

            if (isFarmer) {
                List<Long> shopIds = currentShopIds(loginUserId);
                if (!shopIds.isEmpty()) {
                    scope.or().in(Goods::getShopId, shopIds);
                }
            }
        });
    }

    private void validatePriceRange(FindGoodsListReqDTO reqDTO) {
        if (reqDTO.getMinPrice() != null
                && reqDTO.getMaxPrice() != null
                && reqDTO.getMinPrice().compareTo(reqDTO.getMaxPrice()) > 0) {
            throw new BizException(ResultCodeEnum.PARAM_NOT_VALID);
        }
    }

    private FindGoodsListRspVO toVO(Goods goods) {
        return FindGoodsListRspVO.builder()
                .id(goods.getId())
                .goodsName(goods.getGoodsName())
                .subtitle(goods.getSubtitle())
                .cover(goods.getCover())
                .price(goods.getPrice())
                .originPrice(goods.getOriginPrice())
                .origin(goods.getOrigin())
                .unit(goods.getUnit())
                .sales(goods.getSales())
                .stock(goods.getStock())
                .categoryId(goods.getCategoryId())
                .shopId(goods.getShopId())
                .status(goods.getStatus())
                .auditStatus(goods.getAuditStatus())
                .createTime(goods.getCreateTime())
                .build();
    }

    private void fillShopName(List<FindGoodsListRspVO> list) {
        if (list == null || list.isEmpty()) {
            return;
        }

        List<Long> shopIds = list.stream()
                .map(FindGoodsListRspVO::getShopId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (shopIds.isEmpty()) {
            return;
        }

        List<Shop> shops = shopMapper.selectList(
                Wrappers.<Shop>lambdaQuery()
                        .select(Shop::getId, Shop::getShopName)
                        .in(Shop::getId, shopIds));

        Map<Long, String> shopNameMap = new HashMap<>();
        for (Shop shop : shops) {
            if (shop.getId() != null) {
                // HashMap 允许 null value，不会 NPE
                shopNameMap.put(shop.getId(), shop.getShopName());
            }
        }

        list.forEach(vo -> {
            String shopName = shopNameMap.get(vo.getShopId());
            vo.setShopName(StringUtils.hasText(shopName) ? shopName : "未知店铺");
        });
    }

    @Override
    public FindGoodsDetailRspVO findGoodsDetail(Long goodsId) {
        Long loginUserId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;

        LambdaQueryWrapper<Goods> wq = Wrappers.<Goods>lambdaQuery()
                .eq(Goods::getId, goodsId);
        applyDetailScope(wq, loginUserId);

        Goods goods = goodsMapper.selectOne(wq);

        if (Objects.isNull(goods)) {
            log.error("==> 商品不存在, goodsId: {}", goodsId);
            throw new BizException(ResultCodeEnum.GOODS_NOT_EXIST);
        }

        Shop shop = shopMapper.selectOne(
                Wrappers.<Shop>lambdaQuery()
                        .select(Shop::getId, Shop::getShopName)
                        .eq(Shop::getId, goods.getShopId())
        );

        return FindGoodsDetailRspVO.builder()
                .id(goods.getId())
                .goodsName(goods.getGoodsName())
                .subtitle(goods.getSubtitle())
                .cover(goods.getCover())
                .images(goods.getImages())
                .price(goods.getPrice())
                .originPrice(goods.getOriginPrice())
                .origin(goods.getOrigin())
                .plantMode(goods.getPlantMode())
                .harvestTime(goods.getHarvestTime())
                .shelfLifeDay(goods.getShelfLifeDay())
                .unit(goods.getUnit())
                .stock(goods.getStock())
                .sales(goods.getSales())
                .detail(goods.getDetail())
                .categoryId(goods.getCategoryId())
                .shopId(goods.getShopId())
                .shopName(shop == null || !StringUtils.hasText(shop.getShopName())
                        ? "未知店铺" : shop.getShopName())
                .build();
    }

    /**
     * 校验商品归属：当前用户必须是该商品所属店铺的店主
     * 必须用 id + shopId 双条件查，不能「先查出来再比较」——那是越权漏洞的温床
     */
    private Goods requireOwnedGoods(Long goodsId) {
        List<Long> shopIds = currentShopIds(StpUtil.getLoginIdAsLong());
        if (shopIds.isEmpty()) {
            throw new BizException(ResultCodeEnum.GOODS_NOT_BELONG_TO_YOU);
        }
        Goods goods = goodsMapper.selectOne(
                Wrappers.<Goods>lambdaQuery()
                        .eq(Goods::getId, goodsId)
                        .in(Goods::getShopId, shopIds));
        if (Objects.isNull(goods)) {
            throw new BizException(ResultCodeEnum.GOODS_NOT_BELONG_TO_YOU);
        }
        return goods;
    }

    /**
     * 取当前用户营业中的店铺
     */
    private Shop requireOpenShop(Long userId) {
        Shop shop = shopMapper.selectOne(
                Wrappers.<Shop>lambdaQuery()
                        .eq(Shop::getUserId, userId)
                        .last("limit 1"));

        if (Objects.isNull(shop)) {
            throw new BizException(ResultCodeEnum.SHOP_NOT_EXIST);
        }

        if (!ShopStatusEnum.OPEN.getCode().equals(shop.getStatus())) {
            throw new BizException(ResultCodeEnum.SHOP_NOT_OPEN);
        }
        return shop;
    }

    /**
     * 校验商品分类：必须存在、启用、且是三级分类
     */
    private void validateCategory(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null || !CategoryStatusEnum.ENABLE.getCode().equals(category.getStatus())) {
            throw new BizException(ResultCodeEnum.GOODS_CATEGORY_INVALID);
        }
        // 只允许挂到三级分类，避免商品挂在一级分类导致列表/统计口径混乱
        if (category.getLevel() == null || category.getLevel() < 3) {
            throw new BizException(ResultCodeEnum.GOODS_CATEGORY_INVALID);
        }
    }


    @Override
    public void publishGoods(GoodsSaveReqDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        Shop shop = requireOpenShop(userId);
        validateCategory(dto.getCategoryId());

        LocalDateTime now = LocalDateTime.now();
        Goods goods = Goods.builder()
                .shopId(shop.getId())
                .categoryId(dto.getCategoryId())
                .goodsName(dto.getGoodsName())
                .subtitle(dto.getSubtitle())
                .cover(dto.getCover())
                .images(dto.getImages())
                .origin(dto.getOrigin())
                .plantMode(dto.getPlantMode())
                .harvestTime(dto.getHarvestTime())
                .shelfLifeDay(dto.getShelfLifeDay())
                .unit(dto.getUnit())
                .price(dto.getPrice())
                .originPrice(dto.getOriginPrice())
                .stock(dto.getStock())
                .sales(0)
                .version(0)
                .detail(dto.getDetail())
                // 新发布的商品一律下架 + 待审，审核通过后由农户自己上架
                .status(GoodsStatusEnum.OFF_SALE.getCode())
                .auditStatus(AuditStatusEnum.PENDING.getCode())
                .deleted(0)
                .createTime(now)
                .updateTime(now)
                .build();

        goodsMapper.insert(goods);

        log.info("商品发布成功, goodsId={}, shopId={}, userId={}", goods.getId(), shop.getId(), userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGoods(Long id, GoodsSaveReqDTO dto) {
        Goods goods = requireOwnedGoods(id);
        validateCategory(dto.getCategoryId());

        Goods update = Goods.builder()
                .id(goods.getId())
                .categoryId(dto.getCategoryId())
                .goodsName(dto.getGoodsName())
                .subtitle(dto.getSubtitle())
                .cover(dto.getCover())
                .images(dto.getImages())
                .origin(dto.getOrigin())
                .plantMode(dto.getPlantMode())
                .harvestTime(dto.getHarvestTime())
                .shelfLifeDay(dto.getShelfLifeDay())
                .unit(dto.getUnit())
                .price(dto.getPrice())
                .originPrice(dto.getOriginPrice())
                .stock(dto.getStock())
                .detail(dto.getDetail())
                .status(GoodsStatusEnum.OFF_SALE.getCode())
                .auditStatus(AuditStatusEnum.PENDING.getCode())
                .updateTime(LocalDateTime.now())
                .build();

        goodsMapper.updateById(update);
        log.info("商品已修改并重新进入待审, goodsId={}", id);
    }
}
