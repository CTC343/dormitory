package com.example.springboot;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com/example/springboot/mapper")
@EnableScheduling
public class SpringbootApplication {
    public static void main(String[] a) {
        SpringApplication.run(SpringbootApplication.class, a);
    }
}
