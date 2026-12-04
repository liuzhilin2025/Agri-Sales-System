package com.practice.agrimall.user.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/3
 * @Version: v1.0.0
 * @Description: 查看个人资料出参
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileRspVO {

    private Long id;

    private String username;

    private String nickname;

    private String mobile;

    private String avatar;

    private Integer userType;

    private Integer status;

    private LocalDateTime createTime;
}
