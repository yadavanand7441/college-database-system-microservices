package com.microservices.professor.rest.cache;

import java.util.Collection;

public interface CacheCatalogProvider {

    Collection<NamedCacheDescriptor> getCacheDescriptors();
}
