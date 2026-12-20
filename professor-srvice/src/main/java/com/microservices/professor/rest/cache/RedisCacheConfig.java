package com.microservices.professor.rest.cache;


import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
@ConditionalOnClass(RedisConnectionFactory.class)
@ConditionalOnProperty(value = "com.microservices.redis.enabled", havingValue = "true", matchIfMissing = false)
public class RedisCacheConfig {

    private final String redisHost;
    private final int redisPort;
    private final String redisPassword;
    private final Duration redisConnectTimeout;
    private final String keyPrefix;
    private final Duration defaultTtl;
    private final CacheCatalogProvider cacheCatalogProvider;


    public RedisCacheConfig(
            @Value("${spring.data.redis.host}") String redisHost,
            @Value("${spring.data.redis.port}") int redisPort,
            @Value("${spring.data.redis.password}") String redisPassword,
            @Value("${spring.data.redis.timeout}") Duration redisConnectTimeout,
            @Value("${spring.cache.redis.key-prefix}") String keyPrefix,
            @Value("${spring.cache.redis.time-to-live}") Duration defaultTtl,
            ObjectProvider<CacheCatalogProvider> cacheCatalogProvider) {

        this.redisHost = redisHost;
        this.redisPort = redisPort;
        this.redisPassword = redisPassword;
        this.redisConnectTimeout = redisConnectTimeout;
        this.keyPrefix = keyPrefix;
        this.defaultTtl = defaultTtl;
        this.cacheCatalogProvider = cacheCatalogProvider.getIfAvailable();
    }

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory, RedisSerializerFactory serializerFactory) {
        RedisCacheConfiguration base = RedisCacheConfiguration.defaultCacheConfig()
                .computePrefixWith(name -> keyPrefix + ":" + name + "::")
                .entryTtl(defaultTtl).disableCachingNullValues();

        // Har cache ke liye alag config
        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();
        if (cacheCatalogProvider != null) {
            for (NamedCacheDescriptor descriptor : cacheCatalogProvider.getCacheDescriptors()) {
                RedisSerializationContext.SerializationPair<Object> pair =
                        RedisSerializationContext.SerializationPair.fromSerializer(serializerFactory.create(descriptor));
                cacheConfigs.put(descriptor.getCacheName(),
                        base.serializeValuesWith(pair));
            }
        }

        return RedisCacheManager.builder(connectionFactory)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }

    @Bean
    public LettuceConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration standaloneConfiguration = new RedisStandaloneConfiguration(redisHost, redisPort);
        standaloneConfiguration.setPassword(redisPassword);

        LettuceClientConfiguration clientConfiguration = LettuceClientConfiguration.builder().commandTimeout(redisConnectTimeout)
                //.useSsl()
                .build();

        return new LettuceConnectionFactory(standaloneConfiguration, clientConfiguration);
    }

}
