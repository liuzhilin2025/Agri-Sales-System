package com.practice.agrimall.common.utils;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.SneakyThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * @Author: 沃淇淋
 * @Date: 2026/11/23
 * @Version: v1.0.0
 * @Description: JSON 工具类
 **/
public class JsonUtils {

    private static ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final Set<String> SENSITIVE_KEYS = new HashSet<>(Arrays.asList(
            "password", "verifycode", "token", "mobile", "phone", "idcard", "secret", "credential"
    ));

    static {
        // JSON 转 Java 对象时，如果 JSON 里有 Java 类没有的字段，不报错
        OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        OBJECT_MAPPER.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        OBJECT_MAPPER.registerModule(new JavaTimeModule());
    }

    @SneakyThrows
    // 将对象转换为 JSON 字符串
    public static String toJsonString(Object obj) {
        return OBJECT_MAPPER.writeValueAsString(obj);
    }

    public static String toMaskedJsonString(Object obj) {
        if (obj == null) {
            return "null";
        }
        try {
            JsonNode node = OBJECT_MAPPER.valueToTree(obj); // 将对象转换为 JSON 树
            maskNode(node);                                 // 对敏感字段进行脱敏
            return OBJECT_MAPPER.writeValueAsString(node);  // 将树转换为 JSON 字符串
        } catch (Exception e) {
            return "[日志序列化失败]";
        }
    }

    private static void maskNode(JsonNode node) {
        if (node == null) {
            return;
        }
        if (node.isObject()) {
            ObjectNode obj = (ObjectNode) node;
            List<String> fieldNames = new ArrayList<>();
            obj.fieldNames().forEachRemaining(fieldNames::add);
            for (String name : fieldNames) {
                JsonNode value = obj.get(name);
                if (isSensitive(name) && value != null && value.isValueNode()) {
                    obj.put(name, maskValue(name, value.asText()));
                } else {
                    maskNode(value);
                }
            }
        } else if (node.isArray()) {
            for (JsonNode child : node) {
                maskNode(child);
            }
        }
    }

    private static boolean isSensitive(String name) {
        if (name == null) {
            return false;
        }
        String lower = name.toLowerCase(Locale.ROOT);
        return SENSITIVE_KEYS.stream().anyMatch(lower::contains);
    }

    private static String maskValue(String name, String value) {
        if (value == null) {
            return null;
        }
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.contains("mobile") || lower.contains("phone")) {
            return value.length() < 7 ? value
                    : value.substring(0, 3) + "****" + value.substring(value.length() - 4);
        }
        if (lower.contains("token")) {
            return value.length() > 8 ? value.substring(0, 8) + "******" : "******";
        }
        return "****";
    }

    /**
     * 初始化 ObjectMapper，供 JacksonConfig 调用，统一序列化行为
     *
     * @param objectMapper
     */
    public static void init(ObjectMapper objectMapper) {
        OBJECT_MAPPER = objectMapper;
    }
}