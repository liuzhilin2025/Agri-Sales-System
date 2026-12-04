package com.practice.agrimall.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/3
 * @Version: v1.0.0
 * @Description: 收货地址
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_address")
public class Address {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String receiver;

    private String mobile;

    /**
     * 省份
     */
    private String province;

    /**
     * 城市
     */
    private String city;

    /**
     * 区/县
     */
    private Boolean district;

    /**
     * 详细地址 (街道、门牌号等)
     */
    private String detail;

    /**
     * 是否默认地址 (1:是, 0:否)
     */
    private Integer isDefault;

    private LocalDateTime createTime;

    /**
     * 是否删除（0:未删除 1:已删除）
     */
    @TableLogic
    private Integer deleted;
}
