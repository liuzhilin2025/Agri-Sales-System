package com.practice.agrimall.common.utils;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * @Author: 沃淇淋
 * @Date: 2026/12/7
 * @Version: v1.0.0
 * @Description:
 **/
public final class IdCardCryptoUtil {

    private static final String AES_TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH = 12;      // GCM 推荐 12 字节 IV
    private static final int GCM_TAG_LENGTH = 128;    // 认证标签 128 bit

    private static final int[] WEIGHTS = {7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2};
    private static final char[] CHECK_CODES = "10X98765432".toCharArray();

    private static final SecureRandom RANDOM = new SecureRandom();

    private static byte[] aesKey;
    private static byte[] hmacKey;

    private IdCardCryptoUtil() {
    }

    /** 应用启动时由 IdCardCryptoConfig 调用 */
    public static void init(String aesKeyBase64, String hmacKeyBase64) {
        aesKey = Base64.getDecoder().decode(aesKeyBase64);
        hmacKey = Base64.getDecoder().decode(hmacKeyBase64);
        if (aesKey.length != 32) {
            throw new IllegalArgumentException("AES 密钥必须是 32 字节（AES-256）");
        }
        if (hmacKey.length < 32) {
            throw new IllegalArgumentException("HMAC 密钥至少 32 字节");
        }
    }

    /** 归一化：去空格 + 末位 x 转大写。校验、hash、加密前必须统一调用 */
    public static String normalize(String raw) {
        return raw == null ? null : raw.trim().toUpperCase();
    }

    /** GB11643 校验位校验 */
    public static boolean validate(String normalized) {
        if (normalized == null || !normalized.matches("^\\d{17}[\\dX]$")) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            sum += (normalized.charAt(i) - '0') * WEIGHTS[i];
        }
        return CHECK_CODES[sum % 11] == normalized.charAt(17);
    }

    /** 脱敏：前 3 + 11 个星号 + 后 4 */
    public static String mask(String normalized) {
        return normalized.substring(0, 3) + "***********" + normalized.substring(14);
    }

    /** AES-256-GCM 加密，输出 base64(iv ‖ ciphertext ‖ tag) */
    public static String encrypt(String plain) {
        try {
            byte[] iv = new byte[GCM_IV_LENGTH];
            RANDOM.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE,
                    new SecretKeySpec(aesKey, "AES"),
                    new GCMParameterSpec(GCM_TAG_LENGTH, iv));

            byte[] cipherText = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));

            byte[] out = new byte[iv.length + cipherText.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(cipherText, 0, out, iv.length, cipherText.length);
            return Base64.getEncoder().encodeToString(out);
        } catch (Exception e) {
            throw new IllegalStateException("身份证加密失败", e);
        }
    }

    /** 解密，输入 base64(iv ‖ ciphertext ‖ tag) */
    public static String decrypt(String cipherBase64) {
        try {
            byte[] all = Base64.getDecoder().decode(cipherBase64);

            byte[] iv = new byte[GCM_IV_LENGTH];
            System.arraycopy(all, 0, iv, 0, GCM_IV_LENGTH);

            Cipher cipher = Cipher.getInstance(AES_TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE,
                    new SecretKeySpec(aesKey, "AES"),
                    new GCMParameterSpec(GCM_TAG_LENGTH, iv));

            byte[] plain = cipher.doFinal(all, GCM_IV_LENGTH, all.length - GCM_IV_LENGTH);
            return new String(plain, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("身份证解密失败", e);
        }
    }

    /** HMAC-SHA256，输出 hex，用于唯一索引和查重 */
    public static String hmac(String normalized) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(hmacKey, "HmacSHA256"));
            byte[] digest = mac.doFinal(normalized.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException("身份证摘要计算失败", e);
        }
    }
}
