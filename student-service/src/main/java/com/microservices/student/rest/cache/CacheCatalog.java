package com.microservices.student.rest.cache;

import com.microservices.student.rest.model.Student;
import com.microservices.student.rest.util.Constants;

public enum CacheCatalog implements NamedCacheDescriptor {

    STUDENT_SINGLE_RECORD(Constants.CACHE_STUDENT_SINGLE_RECORD, CacheValueType.SINGLE_ENTITY, Student.class),
    ALL_STUDENT_RECORDS(Constants.CACHE_ALL_STUDENT_RECORDS, CacheValueType.ENTITY_LIST, Student.class);

    private final String cacheName;
    private final CacheValueType cacheValueType;
    private final Class<?> elementClass;

    CacheCatalog(String cacheName, CacheValueType cacheValueType, Class<?> elementClass) {
        this.cacheName = cacheName;
        this.cacheValueType = cacheValueType;
        this.elementClass = elementClass;
    }

    @Override
    public String getCacheName() {
        return cacheName;
    }

    @Override
    public CacheValueType getValueType() {
        return cacheValueType;
    }

    @Override
    public Class<?> getElementClass() {
        return elementClass;
    }
}
