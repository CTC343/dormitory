package com.example.springboot.common;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @javax.annotation.Resource private com.example.springboot.service.MaintenanceWorkerService workers;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor(workers))
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/admin/login",
                        "/stu/login",
                        "/stu/register",
                        "/worker/login",
                        "/dormManager/login",
                        "/files/initAvatar/**",
                        "/files/image/**"
                );
    }
}
