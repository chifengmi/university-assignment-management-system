package com.homework.config;

import com.homework.config.JwtAuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

/**
 * Web MVC 配置类
 * 配置: 跨域支持、拦截器注册、静态资源映射
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtAuthInterceptor jwtAuthInterceptor;

    @Autowired
    private RoleCheckInterceptor roleCheckInterceptor;

    /**
     * 注册拦截器链: JWT认证 → 角色权限校验
     * 登录和注册接口不需要认证，其余接口都需要携带有效Token
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 第一层：JWT 认证拦截器（验证登录态）
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/login",
                        "/auth/register",
                        "/auth/reset-password"
                );

        // 第二层：角色权限校验拦截器（读取 @RequireRole 注解）
        registry.addInterceptor(roleCheckInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/login",
                        "/auth/register",
                        "/auth/reset-password"
                );
    }

    /**
     * 跨域配置 - 允许前端Vue项目访问
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    /**
     * 文件上传目录作为静态资源暴露
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:E:/project/web/htmlmax/springboot_back/uploads/");
    }
}
