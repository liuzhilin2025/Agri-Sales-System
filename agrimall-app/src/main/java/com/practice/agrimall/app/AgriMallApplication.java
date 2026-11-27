package com.practice.agrimall.app;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.practice.agrimall")
@EnableRetry // 开启 Spring Retry 重试功能
@EnableScheduling // 开启 Spring 定时任务功能
public class AgriMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgriMallApplication.class, args);
    }
}
