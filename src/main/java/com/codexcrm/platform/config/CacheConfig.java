package com.codexcrm.platform.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;

@Configuration
@ConditionalOnProperty(prefix = "crm.cache", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CacheConfig {
    @Bean
    RedisCacheManagerBuilderCustomizer cacheCustomizer(
            @Value("${crm.cache.metadata-ttl-seconds:300}") long metadataTtl,
            @Value("${crm.cache.permissions-ttl-seconds:300}") long permissionsTtl
    ) {
        return builder -> builder
                .withCacheConfiguration("metadata",
                        RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofSeconds(metadataTtl)))
                .withCacheConfiguration("permissions",
                        RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofSeconds(permissionsTtl)))
                .withCacheConfiguration("workflows",
                        RedisCacheConfiguration.defaultCacheConfig().entryTtl(Duration.ofSeconds(metadataTtl)));
    }
}
