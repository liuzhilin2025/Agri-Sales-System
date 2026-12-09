package com.practice.agrimall.user.model.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/3
 * @Version: v1.0.0
 * @Description: 个人资料出参（本人视角，只读，不含密码等敏感字段）
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileRspVO {

    /** 用户 ID */
    private Long id;

    /** 登录账号，注册后不可修改 */
    private String username;

    /** 昵称，可修改，用于界面展示 */
    private String nickname;

    /** 手机号（本人资料返回完整号码） */
    private String mobile;

    /** 头像地址 */
    private String avatar;

    /** 用户类型：语义字符串 CONSUMER / FARMER / ADMIN / UNKNOWN */
    private String userType;

    /** 店铺 ID，null 表示当前没有店铺 */
    private Long shopId;

    /** 入驻申请状态：null=从未申请，0=待审核，1=通过，2=驳回。取最新一条申请 */
    private Integer applyStatus;

    /** 注册时间 */
    private LocalDateTime createTime;
}
