package com.example.crm.activity.api;

import java.util.Optional;
import java.util.UUID;

import com.example.crm.activity.api.dto.ActivityFeedPageDto;
import com.example.crm.activity.domain.ActivityType;
import com.example.crm.activity.service.ActivityFeedService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/clients/{clientId}/activities")
@Validated
public class ClientActivityFeedController {

    private final ActivityFeedService activityFeedService;

    public ClientActivityFeedController(ActivityFeedService activityFeedService) {
        this.activityFeedService = activityFeedService;
    }

    /**
     * Returns a paginated activity feed for a client, newest first.
     *
     * @param clientId CRM client identifier
     * @param type optional filter (CALL, EMAIL, MEETING, NOTE, TASK, OTHER)
     * @param page zero-based page index
     * @param size page size (max 100)
     */
    @GetMapping
    public Mono<ActivityFeedPageDto> getActivityFeed(
            @PathVariable UUID clientId,
            @RequestParam(required = false) ActivityType type,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return activityFeedService.getFeed(clientId, Optional.ofNullable(type), page, size);
    }
}
