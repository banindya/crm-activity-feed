package com.example.crm.activity.service;

import com.example.crm.activity.api.dto.ActivityFeedItemDto;
import com.example.crm.activity.domain.ClientActivity;

final class ActivityFeedMapper {

    private ActivityFeedMapper() {
    }

    static ActivityFeedItemDto toDto(ClientActivity entity) {
        if (entity == null) {
            return null;
        }
        return new ActivityFeedItemDto(
                entity.getId(),
                entity.getClientId(),
                entity.getActivityType(),
                entity.getTitle(),
                entity.getDetail(),
                entity.getMetadata(),
                entity.getOccurredAt(),
                entity.getActorId());
    }
}
