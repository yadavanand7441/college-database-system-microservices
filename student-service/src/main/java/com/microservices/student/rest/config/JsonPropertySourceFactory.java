package com.microservices.student.rest.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.core.io.support.PropertySourceFactory;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class JsonPropertySourceFactory implements PropertySourceFactory {
    @Override
    public PropertySource<?> createPropertySource(String name, EncodedResource resource) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> source = mapper.readValue(resource.getInputStream(),
                new TypeReference<Map<String, Object>>() {
                });

        Map<String, Object> flattened = new LinkedHashMap<>();
        flatten("", source, flattened);

        String sourceName = Optional.ofNullable(name).orElseGet(() -> Optional.ofNullable
                (resource.getResource().getFilename()).orElse("default"));
        return new MapPropertySource(sourceName, flattened);
    }

    private void flatten(String prefix, Map<String, Object> source, Map<String, Object> target) {
        source.forEach((key, value) -> {
            String fullKey = prefix.isEmpty() ? key : (prefix + " " + key);

            if (value instanceof Map) {
                flatten(fullKey, (Map<String, Object>) value, target);
            } else {
                target.put(fullKey, value);
            }
        });

    }

}
