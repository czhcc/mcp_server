package com.trs.controller;

import com.trs.service.ApiKeyService;
import com.trs.service.dto.ApiKeyDetail;
import com.trs.util.Result;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * API Key 管理控制器
 *
 * @author czh
 * @since 2026-08-13
 */
@RestController
@RequestMapping("/api/api-keys")
@RequiredArgsConstructor
@Slf4j
public class ApiKeyController {

    private final ApiKeyService apiKeyService;

    @GetMapping
    public Result<List<ApiKeyDetail>> list() {
        return Result.success(apiKeyService.findAll());
    }

    @GetMapping("/{id}")
    public Result<ApiKeyDetail> getById(@PathVariable Long id) {
        return Result.success(apiKeyService.findById(id));
    }

    @PostMapping
    public Result<ApiKeyDetail> create(@RequestBody CreateRequest request) {
        return Result.success(apiKeyService.create(
                request.getName(), request.getDescription(), request.getEndpointIds()));
    }

    @PutMapping("/{id}")
    public Result<ApiKeyDetail> update(@PathVariable Long id, @RequestBody UpdateRequest request) {
        return Result.success(apiKeyService.update(
                id, request.getName(), request.getDescription(),
                request.getEnabled(), request.getExpiresAt()));
    }

    @PutMapping("/{id}/endpoints")
    public Result<ApiKeyDetail> updateEndpoints(@PathVariable Long id,
                                                 @RequestBody UpdateEndpointsRequest request) {
        return Result.success(apiKeyService.updateEndpoints(id, request.getEndpointIds()));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        apiKeyService.delete(id);
        return Result.success();
    }

    @Data
    public static class CreateRequest {
        private String name;
        private String description;
        private List<Long> endpointIds;
    }

    @Data
    public static class UpdateRequest {
        private String name;
        private String description;
        private Boolean enabled;
        private LocalDateTime expiresAt;
    }

    @Data
    public static class UpdateEndpointsRequest {
        private List<Long> endpointIds;
    }
}
