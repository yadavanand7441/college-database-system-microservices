package com.microservices.book.rest.cache;

public interface CacheDescriptor {

    CacheValueType getValueType();

    Class<?> getElementClass();
}
