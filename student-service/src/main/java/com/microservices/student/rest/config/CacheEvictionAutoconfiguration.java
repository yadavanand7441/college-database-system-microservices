package com.microservices.student.rest.config;

import com.microservices.student.rest.controller.CacheEvictionController;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(CacheManager.class)
public class CacheEvictionAutoconfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CacheEvictionController cacheEvictionController(CacheManager cacheManager) {
        return new CacheEvictionController(cacheManager);
    }
}
