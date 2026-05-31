package com.example.mental_health.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 确保目录存在
        File folder = new File(System.getProperty("user.dir"), "uploads");
        if (!folder.exists()) {
            folder.mkdirs();
        }

        // 🔥 核心修复：读取映射必须用【相对路径】(file:uploads/)，彻底杜绝 Windows 盘符解析导致的 502 崩溃！
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
    }
}