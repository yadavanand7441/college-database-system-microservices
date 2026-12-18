package com.microservices.student.rest.cache;

public interface CacheDescriptor {

    CacheValueType getValueType();

    Class<?> getElementClass();
}
