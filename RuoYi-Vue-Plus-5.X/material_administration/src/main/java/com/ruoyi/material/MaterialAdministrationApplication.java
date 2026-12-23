package com.ruoyi.material;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 资料管理模块启动类
 */
@SpringBootApplication
@MapperScan("com.ruoyi.material.mapper")
public class MaterialAdministrationApplication {

    public static void main(String[] args) {
        SpringApplication.run(MaterialAdministrationApplication.class, args);
    }
}
