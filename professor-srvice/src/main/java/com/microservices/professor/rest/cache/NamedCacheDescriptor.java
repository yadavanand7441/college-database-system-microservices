package com.microservices.professor.rest.cache;

public interface NamedCacheDescriptor extends CacheDescriptor {

    String getCacheName();
}
