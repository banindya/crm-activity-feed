package com.example.crm.activity.service;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import com.example.crm.activity.api.dto.ActivityFeedItemDto;
import com.example.crm.activity.api.dto.ActivityFeedPageDto;
import com.example.crm.activity.domain.ActivityType;
import com.example.crm.activity.repo.ClientActivityRepository;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;

@Service
public class ActivityFeedService {

    private static final String CACHE_KEY_PREFIX = "crm:activity:feed:";

    private final ClientActivityRepository repository;
    private final ReactiveRedisTemplate<String, ActivityFeedPageDto> activityFeedRedis;
    private final CircuitBreaker activityFeedCircuitBreaker;
    private final Duration cacheTtl;

    public ActivityFeedService(
            ClientActivityRepository repository,
            ReactiveRedisTemplate<String, ActivityFeedPageDto> activityFeedRedis,
            CircuitBreaker activityFeedCircuitBreaker,
            @Value("${app.cache.activity-feed-ttl:PT2M}") Duration cacheTtl) {
        this.repository = repository;
        this.activityFeedRedis = activityFeedRedis;
        this.activityFeedCircuitBreaker = activityFeedCircuitBreaker;
        this.cacheTtl = cacheTtl;
    }

    public Mono<ActivityFeedPageDto> getFeed(
            UUID clientId, Optional<ActivityType> activityType, int page, int size) {
        String key = buildCacheKey(clientId, activityType, page, size);
        return activityFeedRedis
                .opsForValue()
                .get(key)
                .switchIfEmpty(loadThroughCircuitBreaker(clientId, activityType, page, size)
                        .flatMap(dto -> activityFeedRedis
                                .opsForValue()
                                .set(key, dto, cacheTtl)
                                .thenReturn(dto)));
    }

    private Mono<ActivityFeedPageDto> loadThroughCircuitBreaker(
            UUID clientId, Optional<ActivityType> activityType, int page, int size) {
        ActivityType typeFilter = activityType.orElse(null);
        long offset = (long) page * size;

        Mono<ActivityFeedPageDto> load = repository
                .findPage(clientId, typeFilter, size, offset)
                .map(ActivityFeedMapper::toDto)
                .collectList()
                .zipWith(repository.count(clientId, typeFilter))
                .map(tuple -> {
                    java.util.List<ActivityFeedItemDto> items = tuple.getT1();
                    long total = tuple.getT2() == null ? 0L : tuple.getT2();
                    ActivityFeedPageDto dto = new ActivityFeedPageDto();
                    dto.setContent(items);
                    dto.setPage(page);
                    dto.setSize(size);
                    dto.setTotalElements(total);
                    dto.setTotalPages(size == 0 ? 0 : (int) Math.ceil((double) total / size));
                    return dto;
                });

        return load.transformDeferred(CircuitBreakerOperator.of(activityFeedCircuitBreaker));
    }

    private static String buildCacheKey(
            UUID clientId, Optional<ActivityType> activityType, int page, int size) {
        String typePart = activityType.map(Enum::name).orElse("_ALL_");
        return CACHE_KEY_PREFIX + clientId + ":" + typePart + ":p" + page + ":s" + size;
    }
}
