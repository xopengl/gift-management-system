package com.gift.management;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 红白事资金收支出管理系统 - 启动类
 * @author Gift Management System
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.gift.management.mapper")
public class GiftManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(GiftManagementApplication.class, args);
    }
}
