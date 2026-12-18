package com.microservices.book.rest.config;

import com.microservices.book.rest.controller.CacheEvictionController;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@ConditionalOnClass(CacheManager.class)
public class CacheEvictionAutoconfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CacheEvictionController cacheEvictionController(CacheManager cacheManager) {
        return new CacheEvictionController(cacheManager);
    }
}
