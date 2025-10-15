package com.magicstore.config;

import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.file.avatar-dir}")
    private String avatarDir;

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // 获取项目根目录的绝对路径
        String projectRoot = System.getProperty("user.dir");
        String absolutePath = Paths.get(projectRoot, avatarDir).toString();

        // 确保路径以斜杠结尾
        if (!absolutePath.endsWith("/") && !absolutePath.endsWith("\\")) {
            absolutePath += "/";
        }

        // 将反斜杠转换为正斜杠
        absolutePath = absolutePath.replace("\\", "/");

        // 配置头像文件的访问路径
        registry.addResourceHandler("/avatars/**", "/img/**")
                .addResourceLocations("file:" + absolutePath)
                .setCachePeriod(3600)
                .resourceChain(true);
    }
}