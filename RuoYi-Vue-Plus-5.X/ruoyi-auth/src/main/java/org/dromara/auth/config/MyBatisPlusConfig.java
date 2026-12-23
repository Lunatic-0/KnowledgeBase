package org.dromara.auth.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("org.dromara.system.mapper")  // 扫描 system 模块的 Mapper
public class MyBatisPlusConfig {
}
