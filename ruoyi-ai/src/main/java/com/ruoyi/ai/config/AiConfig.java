
package com.ruoyi.ai.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ComponentScan;

@Configuration
@ComponentScan("com.ruoyi.ai")
@MapperScan("com.ruoyi.ai.mapper")  // 添加这行，扫描ai模块的mapper
public class AiConfig {
}