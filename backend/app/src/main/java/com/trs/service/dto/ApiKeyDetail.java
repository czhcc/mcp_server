package com.trs.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * API Key 详情 DTO
 *
 * @author czh
 * @since 2026-08-13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiKeyDetail {

    private Long id;
    private String name;
    private String description;
    private String apiKey;
    private Boolean enabled;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<EndpointInfo> endpoints;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EndpointInfo {
        private Long id;
        private String name;
        private String path;
    }
}
