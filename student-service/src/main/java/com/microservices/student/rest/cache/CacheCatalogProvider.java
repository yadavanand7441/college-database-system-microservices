package com.microservices.student.rest.cache;

import java.util.Collection;

public interface CacheCatalogProvider {

    Collection<NamedCacheDescriptor> getCacheDescriptors();
}
