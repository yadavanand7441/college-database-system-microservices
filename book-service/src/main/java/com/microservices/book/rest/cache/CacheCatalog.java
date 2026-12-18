package com.microservices.book.rest.cache;

import com.microservices.book.rest.model.Book;
import com.microservices.book.rest.util.Constants;

public enum CacheCatalog implements NamedCacheDescriptor {


    BOOK_SINGLE_RECORD(Constants.SINGLE_CACHE_BOOK_RECORD, CacheValueType.SINGLE_ENTITY, Book.class),
    ALL_BOOKS_RECORDS(Constants.ALL_CACHE_BOOK_RECORDS, CacheValueType.ENTITY_LIST, Book.class);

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
