package com.microservices.professor.rest.cache;

import com.microservices.professor.rest.model.Book;
import com.microservices.professor.rest.model.Professor;
import com.microservices.professor.rest.model.Student;
import com.microservices.professor.rest.util.Constants;

public enum CacheCatalog implements NamedCacheDescriptor {


    PROFESSOR_SINGLE_RECORD(Constants.PROFESSOR_SINGLE_RECORD, CacheValueType.SINGLE_ENTITY, Professor.class),
    ALL_PROFESSORS(Constants.ALL_PROFESSOR_RECORDS, CacheValueType.ENTITY_LIST, Professor.class),
    STUDENT_SINGLE_RECORD(Constants.STUDENT_SINGLE_RECORD, CacheValueType.SINGLE_ENTITY, Student.class),
    ALL_STUDENTS(Constants.ALL_STUDENT_RECORDS, CacheValueType.ENTITY_LIST, Student.class),
    BOOK_SINGLE_RECORD(Constants.BOOK_SINGLE_RECORD, CacheValueType.SINGLE_ENTITY, Book.class),
    ALL_BOOKS(Constants.ALL_BOOK_RECORDS, CacheValueType.ENTITY_LIST, Book.class);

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
