package com.microservices.student.rest.cache;

public interface NamedCacheDescriptor extends CacheDescriptor {

    String getCacheName();
}
