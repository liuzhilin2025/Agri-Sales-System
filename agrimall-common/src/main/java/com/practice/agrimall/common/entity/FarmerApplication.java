package com.practice.agrimall.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/2
 * @Version: v1.0.0
 * @Description:
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("sys_farmerapply")
public class FarmerApplication {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String realName;

    private String idCardCipher;

    private String mobile;

    private String region;

    private String productScope;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> materialUrls;

    /**
     * 审核状态（0待审 1通过 2驳回）
     */
    private Integer status;

    private String rejectReason;

    private Long auditBy;

    private LocalDateTime auditTime;

    private LocalDateTime applyTime;

    private String idCardHash;

    private String idCardMask;
}
