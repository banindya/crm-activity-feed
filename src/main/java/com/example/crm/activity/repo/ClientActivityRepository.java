package com.example.crm.activity.repo;

import java.util.UUID;

import com.example.crm.activity.domain.ActivityType;
import com.example.crm.activity.domain.ClientActivity;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClientActivityRepository extends ReactiveCrudRepository<ClientActivity, UUID> {

    @Query("""
            SELECT * FROM client_activity
            WHERE client_id = :clientId
            ORDER BY occurred_at DESC
            LIMIT :limit OFFSET :offset
            """)
    Flux<ClientActivity> findPageByClient(UUID clientId, int limit, long offset);

    @Query("""
            SELECT * FROM client_activity
            WHERE client_id = :clientId AND activity_type = :activityType
            ORDER BY occurred_at DESC
            LIMIT :limit OFFSET :offset
            """)
    Flux<ClientActivity> findPageByClientAndType(
            UUID clientId, String activityType, int limit, long offset);

    @Query("SELECT COUNT(*) FROM client_activity WHERE client_id = :clientId")
    Mono<Long> countByClientId(UUID clientId);

    @Query("""
            SELECT COUNT(*) FROM client_activity
            WHERE client_id = :clientId AND activity_type = :activityType
            """)
    Mono<Long> countByClientIdAndType(UUID clientId, String activityType);

    default Flux<ClientActivity> findPage(UUID clientId, ActivityType type, int limit, long offset) {
        if (type == null) {
            return findPageByClient(clientId, limit, offset);
        }
        return findPageByClientAndType(clientId, type.name(), limit, offset);
    }

    default Mono<Long> count(UUID clientId, ActivityType type) {
        if (type == null) {
            return countByClientId(clientId);
        }
        return countByClientIdAndType(clientId, type.name());
    }
}
