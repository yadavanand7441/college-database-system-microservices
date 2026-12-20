package com.microservices.professor.rest.cache;

public interface CacheDescriptor {

    CacheValueType getValueType();

    Class<?> getElementClass();
}
