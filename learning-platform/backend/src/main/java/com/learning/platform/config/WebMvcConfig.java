package com.learning.platform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 静态资源配置：
 * 将 /uploads/** 映射到项目根目录下的 ./uploads/ 目录，
 * 这样数据库里存的 /uploads/resources/xxx.xxx 就可以直接通过
 * http://localhost:8081/api/uploads/resources/xxx.xxx 访问。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 注意：这里的文件路径是相对于应用启动目录的
        registry
                .addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
    }
}
