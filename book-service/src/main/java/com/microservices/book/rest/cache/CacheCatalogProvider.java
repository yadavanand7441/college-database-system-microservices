package com.microservices.book.rest.cache;

import java.util.Collection;

public interface CacheCatalogProvider {

    Collection<NamedCacheDescriptor> getCacheDescriptors();
}
