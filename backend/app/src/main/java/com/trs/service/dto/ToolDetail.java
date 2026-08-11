package com.trs.service.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工具详情 DTO（含版本和参数）
 *
 * @author czh
 * @since 2026-08-11
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ToolDetail {

    private Long id;
    private Long endpointId;
    private String name;
    private String description;
    private String status;
    private Long publishedVersionId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<VersionInfo> versions;
    private VersionInfo latestVersion;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class VersionInfo {
        private Long id;
        private Integer versionNumber;
        private String scriptContent;
        private LocalDateTime createdAt;
        private List<ParamInfo> params;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ParamInfo {
        private Long id;
        private String name;
        private String description;
        private String dataType;
        private Boolean required;
        private Integer sortOrder;
    }
}
