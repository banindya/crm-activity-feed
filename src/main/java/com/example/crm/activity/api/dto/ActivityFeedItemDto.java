package com.example.crm.activity.api.dto;

import java.time.Instant;
import java.util.UUID;

import com.example.crm.activity.domain.ActivityType;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ActivityFeedItemDto {

    private UUID id;
    private UUID clientId;
    private ActivityType activityType;
    private String title;
    private String detail;
    private String metadata;
    private Instant occurredAt;
    private UUID actorId;
}
