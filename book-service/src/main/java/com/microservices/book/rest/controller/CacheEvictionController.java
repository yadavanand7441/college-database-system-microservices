package com.microservices.book.rest.controller;

import com.microservices.book.rest.logging.AppLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.HtmlUtils;

@CrossOrigin
@RestController
@RequestMapping("internal/cache")
public class CacheEvictionController {

    private final CacheManager cacheManager;

    @Autowired
    public CacheEvictionController(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    @DeleteMapping("/{cacheName}")
    public ResponseEntity<String> clearCacheByName(@PathVariable String cacheName) {
        String safeCacheName = HtmlUtils.htmlEscape(cacheName);
        Cache cache = cacheManager.getCache(cacheName);

        if (cache == null) {
            return ResponseEntity.badRequest().body("Cache not found: " + safeCacheName);
        }
        cache.clear();
        return ResponseEntity.ok("Cache cleared " + safeCacheName);
    }

    @DeleteMapping
    public ResponseEntity<String> clearAllCache() {
        cacheManager.getCacheNames().forEach(cacheName -> {
            cacheManager.getCache(cacheName).clear();
            AppLogger.info(CacheEvictionController.class, "Cache cleared " + cacheName);
        });
        return ResponseEntity.ok("All cache cleared ");
    }
}
