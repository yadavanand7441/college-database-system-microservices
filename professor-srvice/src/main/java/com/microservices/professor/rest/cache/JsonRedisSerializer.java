package com.microservices.professor.rest.cache;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.Nullable;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;


public class JsonRedisSerializer implements RedisSerializer<Object> {

    private final ObjectMapper mapper;
    private final JavaType javaType;

    public JsonRedisSerializer(ObjectMapper mapper, JavaType javaType) {
        this.mapper = mapper;
        this.javaType = javaType;
    }

    @Override
    public byte[] serialize(Object value) throws SerializationException {
        if (value == null) {
            return new byte[0];
        }
        try {
            return mapper.writeValueAsBytes(value);
        } catch (Exception e) {
            throw new SerializationException("serialization failed ", e);
        }
    }

    @Override
    public @Nullable Object deserialize(byte[] bytes) throws SerializationException {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            return mapper.readValue(bytes, javaType);
        } catch (Exception e) {
            throw new SerializationException("deserialization failed ", e);
        }
    }
}
