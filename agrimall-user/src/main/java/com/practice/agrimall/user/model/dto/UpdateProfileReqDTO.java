package com.practice.agrimall.user.model.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/4
 * @Version: v1.0.0
 * @Description: 修改个人资料入参（只允许改展示字段，不含 userType/status/mobile 等敏感字段）
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateProfileReqDTO {

    /** 昵称，可为空表示不修改 */
    @Size(max = 20, message = "昵称最多 20 个字符")
    private String nickname;

    /** 头像地址，可为空表示不修改 */
    @Size(max = 500, message = "头像地址最多 500 个字符")
    @Pattern(regexp = "^https?://.*$", message = "头像地址必须是 http(s) 链接")
    private String avatar;
}
