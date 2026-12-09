package com.practice.agrimall.common.config;

import com.practice.agrimall.common.utils.IdCardCryptoUtil;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/7
 * @Version: v1.0.0
 * @Description: 启动时把配置里的密钥注入 IdCardCryptoUtil
 **/
@Configuration
public class IdCardCryptoConfig {

    @Value("${agrimall.id-card.aes-key}")
    private String aesKey;

    @Value("${agrimall.id-card.hmac-key}")
    private String hmacKey;

    @PostConstruct
    public void init() {
        IdCardCryptoUtil.init(aesKey, hmacKey);
    }
}
