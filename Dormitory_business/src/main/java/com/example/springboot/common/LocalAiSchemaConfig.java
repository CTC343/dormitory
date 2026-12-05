package com.example.springboot.common;

import javax.sql.DataSource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.context.annotation.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.*;

@Configuration
@Profile("local")
@ConditionalOnClass(name = "org.h2.Driver")
public class LocalAiSchemaConfig {
    @Bean
    @DependsOnDatabaseInitialization
    public DataSourceInitializer aiRepairSchemaInitializer(DataSource a) {
        ResourceDatabasePopulator b =
                new ResourceDatabasePopulator(new ClassPathResource("schema-ai-h2.sql"));
        b.setContinueOnError(false);
        DataSourceInitializer c = new DataSourceInitializer();
        c.setDataSource(a);
        c.setDatabasePopulator(b);
        return c;
    }
}
