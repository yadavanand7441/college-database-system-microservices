package com.microservices.professor.rest.cache;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class CacheCatalogConfiguration {

    @Bean
    public CacheCatalogProvider cacheCatalogProvider() {
        return () -> List.of(CacheCatalog.values());
    }
}
