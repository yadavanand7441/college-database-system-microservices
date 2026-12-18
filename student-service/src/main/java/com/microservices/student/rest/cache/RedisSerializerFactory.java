package com.microservices.student.rest.cache;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;


import java.util.List;

@Component
@ComponentScan(basePackages = {"com.microservices.rest"})
public class RedisSerializerFactory {

    private final ObjectMapper mapper;

    public RedisSerializerFactory(ObjectMapper mapper) {
        this.mapper = mapper;
        this.mapper.registerModule(new JavaTimeModule());
    }

    public RedisSerializer<Object> create(CacheDescriptor descriptor) {
        return switch (descriptor.getValueType()) {
            case SINGLE_ENTITY -> entity(descriptor.getElementClass());
            case ENTITY_LIST -> entityList(descriptor.getElementClass());
            case STRING_LIST -> stringList();
        };
    }

    private RedisSerializer<Object> entity(Class<?> type) {
        JavaType javaType = mapper.getTypeFactory().constructType(type);
        return cast(new JsonRedisSerializer(mapper, javaType));
    }

    private RedisSerializer<Object> entityList(Class<?> elementType) {
        JavaType type = mapper.getTypeFactory().constructCollectionType(List.class, elementType);
        return cast(new JsonRedisSerializer(mapper, type));
    }

    private RedisSerializer<Object> stringList() {
        JavaType type = mapper.getTypeFactory().constructCollectionType(List.class, String.class);
        return cast(new JsonRedisSerializer(mapper, type));
    }

    @SuppressWarnings("unchecked")
    private RedisSerializer<Object> cast(RedisSerializer<?> serializer) {
        return (RedisSerializer<Object>) serializer;
    }
}
