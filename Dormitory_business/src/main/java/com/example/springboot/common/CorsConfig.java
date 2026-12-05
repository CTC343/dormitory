package com.example.springboot.common;

import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.cors.*;
import org.springframework.web.filter.CorsFilter;
import java.util.Arrays;

@Configuration
public class CorsConfig {
    @Value("${app.cors.allowed-origins:http://localhost:8080,http://127.0.0.1:8080}")
    private String[] allowedOrigins;

    private CorsConfiguration buildConfig() {
        CorsConfiguration a = new CorsConfiguration();
        a.setAllowedOriginPatterns(Arrays.asList(allowedOrigins));
        a.addAllowedHeader("*");
        a.addAllowedMethod("*");
        a.setAllowCredentials(true);
        a.setMaxAge(3600L);
        return a;
    }

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource b = new UrlBasedCorsConfigurationSource();
        b.registerCorsConfiguration("/**", buildConfig());
        return new CorsFilter(b);
    }
}
