package com.practice.agrimall.user.utils;

import java.util.concurrent.ThreadLocalRandom;

public final class UsernameUtil {

    private static final String PREFIX = "u_";

    private static final String CHARS =
            "abcdefghijklmnopqrstuvwxyz0123456789";

    private static final int SUFFIX_LENGTH = 10;

    private UsernameUtil() {}

    /**
     * 生成微信号风格的用户名，例如：u_a3f9k2m1q8
     */
    public static String generate() {
        StringBuilder sb = new StringBuilder(PREFIX);
        for (int i = 0; i < SUFFIX_LENGTH; i++) {
            sb.append(CHARS.charAt(
                    ThreadLocalRandom.current().nextInt(CHARS.length())
            ));
        }
        return sb.toString();
    }
}
