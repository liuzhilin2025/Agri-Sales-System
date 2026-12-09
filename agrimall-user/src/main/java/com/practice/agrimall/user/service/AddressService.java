package com.practice.agrimall.user.service;

import com.practice.agrimall.user.model.dto.AddressReqDTO;
import com.practice.agrimall.user.model.vo.AddressRspVO;

import java.util.List;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/7
 * @Version: v1.0.0
 * @Description:
 **/
public interface AddressService {

    /** 查询我的地址列表 */
    List<AddressRspVO> listAddresses();

    /** 新增地址，返回带 id 的地址 */
    AddressRspVO addAddress(AddressReqDTO reqDTO);

    /** 修改地址 */
    void updateAddress(Long id, AddressReqDTO reqDTO);

    /** 删除地址 */
    void deleteAddress(Long id);

    /** 设置默认地址 */
    void setDefaultAddress(Long id);
}
