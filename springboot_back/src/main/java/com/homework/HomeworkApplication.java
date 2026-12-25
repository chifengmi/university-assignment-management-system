package com.homework;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 高校课程作业提交与批改管理系统 - 启动类
 * 技术栈: SpringBoot 3.2 + MyBatis + MySQL 8.0 + JWT
 */
@MapperScan("com.homework.mapper")
@SpringBootApplication
@EnableScheduling
public class HomeworkApplication {

    public static void main(String[] args) {
        SpringApplication.run(HomeworkApplication.class, args);
        System.out.println("==============================");
        System.out.println("  作业管理系统启动成功! 访问地址: http://localhost:8080/api");
        System.out.println("==============================");
    }
}
