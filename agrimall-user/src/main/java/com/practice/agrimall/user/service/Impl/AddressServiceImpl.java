package com.practice.agrimall.user.service.Impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.practice.agrimall.common.entity.Address;
import com.practice.agrimall.common.enums.ResultCodeEnum;
import com.practice.agrimall.common.exception.BizException;
import com.practice.agrimall.common.mapper.AddressMapper;
import com.practice.agrimall.user.model.dto.AddressReqDTO;
import com.practice.agrimall.user.model.vo.AddressRspVO;
import com.practice.agrimall.user.service.AddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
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
public class AddressServiceImpl implements AddressService {

    private static final int MAX_ADDRESS_COUNT = 20;

    private final AddressMapper addressMapper;

    @Override
    public List<AddressRspVO> listAddresses() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<Address> addressList = addressMapper.selectList(Wrappers.<Address>lambdaQuery()
                .eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getCreateTime));

        return addressList.stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    public AddressRspVO addAddress(AddressReqDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();

        Long count = addressMapper.selectCount(Wrappers.<Address>lambdaQuery()
                .eq(Address::getUserId, userId));
        if (count >= MAX_ADDRESS_COUNT) {
            throw new BizException(ResultCodeEnum.ADDRESS_LIMIT_EXCEEDED);
        }

        Address address = new Address();
        address.setUserId(userId);
        address.setReceiver(dto.getReceiver());
        address.setMobile(dto.getMobile());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetail(dto.getDetail());
        address.setIsDefault(count == 0 ? 1 : 0);
        address.setCreateTime(LocalDateTime.now());

        addressMapper.insert(address);

        return toVO(address);
    }

    @Override
    public void updateAddress(Long id, AddressReqDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        Address address = findOwnedAddress(id, userId);

        address.setReceiver(dto.getReceiver());
        address.setMobile(dto.getMobile());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetail(dto.getDetail());

        addressMapper.updateById(address);
    }

    @Override
    public void deleteAddress(Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        Address address = findOwnedAddress(id, userId);

        addressMapper.deleteById(id);

        // 删的是默认地址时，把剩余最早的一个补成默认
        if (Integer.valueOf(1).equals(address.getIsDefault())) {
            Address fallback = addressMapper.selectOne(Wrappers.<Address>lambdaQuery()
                    .eq(Address::getUserId, userId)
                    .orderByAsc(Address::getCreateTime)
                    .last("limit 1"));
            if (Objects.nonNull(fallback)) {
                addressMapper.update(null, Wrappers.<Address>lambdaUpdate()
                        .set(Address::getIsDefault, 1)
                        .eq(Address::getId, fallback.getId()));
            }
        }
    }

    @Override
    @Transactional
    public void setDefaultAddress(Long id) {
        Long userId = StpUtil.getLoginIdAsLong();
        findOwnedAddress(id, userId);

        // 先清空该用户所有默认标记
        addressMapper.update(null, Wrappers.<Address>lambdaUpdate()
                .set(Address::getIsDefault, 0)
                .eq(Address::getUserId, userId));

        // 再设置目标为默认地址
        addressMapper.update(null, Wrappers.<Address>lambdaUpdate()
                .set(Address::getIsDefault, 1)
                .eq(Address::getId, id)
                .eq(Address::getUserId, userId));
    }

    /**
     * 按 id + userId 查地址，既防越权也保证 selectOne 结果唯一
     */
    private Address findOwnedAddress(Long id, Long userId) {
        Address address = addressMapper.selectOne(Wrappers.<Address>lambdaQuery()
                .eq(Address::getId, id)
                .eq(Address::getUserId, userId));
        if (Objects.isNull(address)) {
            throw new BizException(ResultCodeEnum.ADDRESS_NOT_EXIST);
        }
        return address;
    }

    /**
     * 实体 -> VO 的显式转换：Integer 0/1 -> Boolean，不依赖任何隐式拷贝
     */
    private AddressRspVO toVO(Address address) {
        return AddressRspVO.builder()
                .id(address.getId())
                .receiver(address.getReceiver())
                .mobile(address.getMobile())
                .province(address.getProvince())
                .city(address.getCity())
                .district(address.getDistrict())
                .detail(address.getDetail())
                .isDefault(Integer.valueOf(1).equals(address.getIsDefault()))
                .createTime(address.getCreateTime())
                .build();
    }
}
