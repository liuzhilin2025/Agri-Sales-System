package com.practice.agrimall.user.service.Impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.practice.agrimall.common.entity.FarmerApplication;
import com.practice.agrimall.common.entity.Shop;
import com.practice.agrimall.common.entity.User;
import com.practice.agrimall.common.enums.*;
import com.practice.agrimall.common.exception.BizException;
import com.practice.agrimall.common.mapper.FarmerApplyMapper;
import com.practice.agrimall.common.mapper.ShopMapper;
import com.practice.agrimall.common.mapper.UserMapper;
import com.practice.agrimall.common.model.PageRspVO;
import com.practice.agrimall.common.utils.IdCardCryptoUtil;
import com.practice.agrimall.user.model.dto.AdminFarmerApplyListReqDTO;
import com.practice.agrimall.user.model.dto.AuditApplyReqDTO;
import com.practice.agrimall.user.model.dto.FarmerApplyReqDTO;
import com.practice.agrimall.user.model.vo.FarmerApplyListRspVO;
import com.practice.agrimall.user.model.vo.FarmerApplyRspVO;
import com.practice.agrimall.user.model.vo.FarmerStatusRspVO;
import com.practice.agrimall.user.service.FarmerApplyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/7
 * @Version: v1.0.0
 * @Description:
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class FarmerApplyServiceImpl implements FarmerApplyService {

    private final FarmerApplyMapper farmerApplyMapper;
    private final UserMapper userMapper;
    private final ShopMapper shopMapper;

    @Override
    public void submitApply(FarmerApplyReqDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();

        User user = userMapper.selectById(userId);
        if (Objects.isNull(user)) {
            throw new BizException(ResultCodeEnum.USER_NOT_EXIST);
        }
        if (UserTypeEnum.FARMER.getCode().equals(user.getUserType())) {
            throw new BizException(ResultCodeEnum.ALREADY_FARMER);
        }

        // 归一化→ 校验位 → 加密 / hash / 脱敏，顺序不能乱
        String normalized = IdCardCryptoUtil.normalize(dto.getIdCard());
        if (!IdCardCryptoUtil.validate(normalized)) {
            throw new BizException(ResultCodeEnum.ID_CARD_INVALID);
        }
        String cipher = IdCardCryptoUtil.encrypt(normalized);
        String hash = IdCardCryptoUtil.hmac(normalized);
        String mask = IdCardCryptoUtil.mask(normalized);

        FarmerApplication existing = farmerApplyMapper.selectOne(
                Wrappers.<FarmerApplication>lambdaQuery()
                        .eq(FarmerApplication::getUserId, userId));

        // 首次申请
        if (Objects.isNull(existing)) {
            FarmerApplication apply = FarmerApplication.builder()
                    .userId(userId)
                    .realName(dto.getRealName())
                    .idCardCipher(cipher)
                    .idCardHash(hash)
                    .idCardMask(mask)
                    .mobile(dto.getMobile())
                    .region(dto.getRegion())
                    .productScope(dto.getProductScope())
                    .materialUrls(dto.getMaterialUrls())
                    .status(AuditStatusEnum.PENDING.getCode())
                    .applyTime(LocalDateTime.now())
                    .build();

            try {
                farmerApplyMapper.insert(apply);
            } catch (DuplicateKeyException e) {
                throw new BizException(ResultCodeEnum.FARMER_APPLY_DUPLICATE);
            }
            return;
        }

        // 已有待审申请
        if (AuditStatusEnum.PENDING.getCode().equals(existing.getStatus())) {
            throw new BizException(ResultCodeEnum.FARMER_APPLY_PENDING);
        }
        // 已通过（正常情况下前面 userType 校验已拦住，这里兜底）
        if (AuditStatusEnum.APPROVED.getCode().equals(existing.getStatus())) {
            throw new BizException(ResultCodeEnum.ALREADY_FARMER);
        }

        // 驳回后重新提交：复用同一条记录，id 不变
        existing.setRealName(dto.getRealName());
        existing.setIdCardCipher(cipher);
        existing.setIdCardHash(hash);
        existing.setIdCardMask(mask);
        existing.setMobile(dto.getMobile());
        existing.setRegion(dto.getRegion());
        existing.setProductScope(dto.getProductScope());
        existing.setMaterialUrls(dto.getMaterialUrls());
        existing.setStatus(AuditStatusEnum.PENDING.getCode());
        existing.setApplyTime(LocalDateTime.now());

        try {
            farmerApplyMapper.updateById(existing);
        } catch (DuplicateKeyException e) {
            throw new BizException(ResultCodeEnum.FARMER_APPLY_DUPLICATE);
        }

        // updateById 默认忽略 null，审核字段必须显式置空
        farmerApplyMapper.update(null, Wrappers.<FarmerApplication>lambdaUpdate()
                .set(FarmerApplication::getRejectReason, null)
                .set(FarmerApplication::getAuditBy, null)
                .set(FarmerApplication::getAuditTime, null)
                .eq(FarmerApplication::getId, existing.getId()));
    }

    @Override
    public FarmerApplyRspVO getMyApply() {
        Long userId = StpUtil.getLoginIdAsLong();

        FarmerApplication apply = farmerApplyMapper.selectOne(
                Wrappers.<FarmerApplication>lambdaQuery()
                        .eq(FarmerApplication::getUserId, userId));

        // 从未申请过，返回 null
        if (Objects.isNull(apply)) {
            return null;
        }

        return toDetailVO(apply);
    }

    private FarmerApplyRspVO toDetailVO(FarmerApplication apply) {
        AuditStatusEnum statusEnum = AuditStatusEnum.getByCode(apply.getStatus());

        return FarmerApplyRspVO.builder()
                .id(apply.getId())
                .realName(apply.getRealName())
                .idCardMask(apply.getIdCardMask())
                .mobile(apply.getMobile())
                .region(apply.getRegion())
                .productScope(apply.getProductScope())
                .materialUrls(apply.getMaterialUrls())
                .status(statusEnum == null ? null : statusEnum.name())
                .rejectReason(apply.getRejectReason())
                .auditTime(apply.getAuditTime())
                .applyTime(apply.getApplyTime())
                .build();
    }

    @Override
    public FarmerStatusRspVO getStatus() {
        Long userId = StpUtil.getLoginIdAsLong();

        User user = userMapper.selectById(userId);
        if (Objects.isNull(user)) {
            throw new BizException(ResultCodeEnum.USER_NOT_EXIST);
        }

        UserTypeEnum userTypeEnum = UserTypeEnum.getByCode(user.getUserType());

        // 一个用户原则上只有一个店铺，limit 1 兜底防止脏数据导致 TooManyResultException
        Shop shop = shopMapper.selectOne(Wrappers.<Shop>lambdaQuery()
                .select(Shop::getId, Shop::getStatus)
                .eq(Shop::getUserId, userId)
                .last("limit 1"));

        FarmerApplication apply = farmerApplyMapper.selectOne(
                Wrappers.<FarmerApplication>lambdaQuery()
                        .select(FarmerApplication::getStatus)
                        .eq(FarmerApplication::getUserId, userId));

        boolean canPublish = userTypeEnum == UserTypeEnum.FARMER
                && Objects.nonNull(shop)
                && ShopStatusEnum.OPEN.getCode().equals(shop.getStatus());

        return FarmerStatusRspVO.builder()
                .userType(userTypeEnum == null ? "UNKNOWN" : userTypeEnum.name())
                .applyStatus(Objects.isNull(apply) ? null : apply.getStatus())
                .shopId(Objects.isNull(shop) ? null : shop.getUserId())
                .canPublish(canPublish)
                .build();
    }

    /**
     * 校验当前登录用户是管理员，返回用户实体
     */
    private User getCurrentAdmin() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userMapper.selectById(userId);
        if (Objects.isNull(user) || !UserTypeEnum.ADMIN.getCode().equals(user.getUserType())) {
            throw new BizException(ResultCodeEnum.FORBIDDEN);
        }
        return user;
    }

    @Override
    public PageRspVO<FarmerApplyListRspVO> pageApply(AdminFarmerApplyListReqDTO dto) {
        getCurrentAdmin();

        Page<FarmerApplication> page = farmerApplyMapper.selectPage(
                new Page<>(dto.safePageNum(), dto.safePageSize()),
                Wrappers.<FarmerApplication>lambdaQuery()
                        .select(FarmerApplication::getId,
                                FarmerApplication::getRealName,
                                FarmerApplication::getMobile,
                                FarmerApplication::getRegion,
                                FarmerApplication::getProductScope,
                                FarmerApplication::getIdCardMask,
                                FarmerApplication::getStatus,
                                FarmerApplication::getApplyTime
                        )
                        .eq(FarmerApplication::getStatus, dto.getStatus())
                        .orderByAsc(FarmerApplication::getApplyTime));

        return PageRspVO.of(page.convert(this::toListVO));
    }

    private FarmerApplyListRspVO toListVO(FarmerApplication apply) {
        AuditStatusEnum statusEnum = AuditStatusEnum.getByCode(apply.getStatus());
        return FarmerApplyListRspVO.builder()
                .id(apply.getId())
                .realName(apply.getRealName())
                .mobile(apply.getMobile())
                .region(apply.getRegion())
                .productScope(apply.getProductScope())
                .idCardMask(apply.getIdCardMask())
                .status(statusEnum == null ? null : statusEnum.name())
                .applyTime(apply.getApplyTime())
                .build();
    }

    @Override
    public FarmerApplyRspVO getApplyDetail(Long id) {
        getCurrentAdmin();

        FarmerApplication apply = farmerApplyMapper.selectById(id);
        if (Objects.isNull(apply)) {
            throw new BizException(ResultCodeEnum.FARMER_APPLY_NOT_EXIST);
        }

        return toDetailVO(apply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditApply(Long id, AuditApplyReqDTO dto) {
        User admin = getCurrentAdmin();

        // 驳回必须填理由
        boolean pass = Boolean.TRUE.equals(dto.getPass());
        if (!pass && !StringUtils.hasText(dto.getRejectReason())) {
            throw new BizException(ResultCodeEnum.REJECT_REASON_EMPTY);
        }

        LocalDateTime now = LocalDateTime.now();
        Integer targetStatus = pass
                ? AuditStatusEnum.APPROVED.getCode()
                : AuditStatusEnum.REJECTED.getCode();

        //    两个管理员并发审核，只有一个能更新成功
        int rows = farmerApplyMapper.update(null, Wrappers.<FarmerApplication>lambdaUpdate()
                .set(FarmerApplication::getStatus, targetStatus)
                .set(FarmerApplication::getRejectReason, pass ? null : dto.getRejectReason())
                .set(FarmerApplication::getAuditBy, admin.getId())
                .set(FarmerApplication::getAuditTime, now)
                .eq(FarmerApplication::getId, id)
                .eq(FarmerApplication::getStatus, AuditStatusEnum.PENDING.getCode()));

        if (rows != 1) {
            throw new BizException(ResultCodeEnum.APPLY_ALREADY_HANDLED);
        }

        // 驳回到此结束
        if (!pass) {
            return;
        }

        FarmerApplication apply = farmerApplyMapper.selectById(id);

        // 升级用户类型：带 user_type=0 条件，防止并发或异常数据下重复升级
        userMapper.update(null, Wrappers.<User>lambdaUpdate()
                .set(User::getUserType, UserTypeEnum.FARMER.getCode())
                .set(User::getUpdateTime, now)
                .eq(User::getId, apply.getUserId())
                .eq(User::getUserType, UserTypeEnum.CONSUMER.getCode()));

        // 建店：已存在则跳过，防止历史数据导致重复建店
        Long shopCount = shopMapper.selectCount(Wrappers.<Shop>lambdaQuery()
                .eq(Shop::getUserId, apply.getUserId()));
        if (shopCount == 0) {
            Shop shop = new Shop();
            shop.setUserId(apply.getUserId());
            shop.setShopName(apply.getRealName() + "的农产品店");
            shop.setRegion(apply.getRegion());
            shop.setStatus(ShopStatusEnum.OPEN.getCode());
            shop.setCreateTime(now);
            shopMapper.insert(shop);
        }

        log.info("入驻申请审核通过, applyId={}, userId={}, adminId={}",
                id, apply.getUserId(), admin.getId());
    }
}
