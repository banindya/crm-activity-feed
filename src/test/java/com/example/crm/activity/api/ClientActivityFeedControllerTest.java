package com.example.crm.activity.api;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.example.crm.activity.api.dto.ActivityFeedItemDto;
import com.example.crm.activity.api.dto.ActivityFeedPageDto;
import com.example.crm.activity.domain.ActivityType;
import com.example.crm.activity.service.ActivityFeedService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@WebFluxTest(controllers = ClientActivityFeedController.class)
class ClientActivityFeedControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ActivityFeedService activityFeedService;

    @Test
    void returnsFeedForClient() {
        UUID clientId = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        ActivityFeedPageDto page = new ActivityFeedPageDto();
        page.setPage(0);
        page.setSize(20);
        page.setTotalElements(1);
        page.setTotalPages(1);
        ActivityFeedItemDto item = new ActivityFeedItemDto(
                UUID.randomUUID(),
                clientId,
                ActivityType.CALL,
                "Test",
                null,
                null,
                Instant.parse("2025-01-01T12:00:00Z"),
                null);
        page.setContent(List.of(item));

        when(activityFeedService.getFeed(eq(clientId), any(), eq(0), eq(20)))
                .thenReturn(Mono.just(page));

        webTestClient
                .get()
                .uri("/api/v1/clients/{clientId}/activities", clientId)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.totalElements")
                .isEqualTo(1)
                .jsonPath("$.content[0].activityType")
                .isEqualTo("CALL");
    }
}
