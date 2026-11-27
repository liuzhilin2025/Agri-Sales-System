package com.practice.agrimall.user.utils;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/27
 * @Version: v1.0.0
 * @Description:
 **/

import java.util.concurrent.ThreadLocalRandom;

/**
 * 昵称生成工具
 */
public final class NicknameUtil {

    /**
     * 昵称前缀
     */
    private static final String PREFIX = "用户";

    /**
     * 随机数字下界（含）：100000
     */
    private static final int MIN = 100_000;

    /**
     * 随机数字上界（不含）：1000000
     */
    private static final int MAX = 1_000_000;

    private NicknameUtil() {
        // 工具类，禁止实例化
    }

    /**
     * 生成随机昵称，格式：用户 + 6 位随机数字，例如 用户382910
     *
     * @return 昵称
     */
    public static String generate() {
        return PREFIX + ThreadLocalRandom.current().nextInt(MIN, MAX);

    }
}
