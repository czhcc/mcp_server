package com.trs.controller;

import com.trs.service.ToolService;
import com.trs.service.dto.ToolDetail;
import com.trs.service.dto.ToolRequest;
import com.trs.service.dto.ToolTestResult;
import com.trs.util.Result;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 工具配置控制器
 *
 * @author czh
 * @since 2026-08-11
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class ToolController {

    private final ToolService toolService;

    @GetMapping("/endpoints/{endpointId}/tools")
    public Result<List<ToolDetail>> listByEndpoint(@PathVariable Long endpointId) {
        return Result.success(toolService.findByEndpointId(endpointId));
    }

    @GetMapping("/tools/{id}")
    public Result<ToolDetail> getById(@PathVariable Long id) {
        return Result.success(toolService.findById(id));
    }

    @PostMapping("/endpoints/{endpointId}/tools")
    public Result<ToolDetail> create(@PathVariable Long endpointId,
                                     @Valid @RequestBody ToolRequest request) {
        return Result.success(toolService.create(endpointId, request));
    }

    @PutMapping("/tools/{id}")
    public Result<ToolDetail> update(@PathVariable Long id,
                                     @Valid @RequestBody ToolRequest request) {
        return Result.success(toolService.update(id, request));
    }

    @DeleteMapping("/tools/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        toolService.delete(id);
        return Result.success();
    }

    @PostMapping("/tools/{id}/publish")
    public Result<ToolDetail> publish(@PathVariable Long id,
                                      @Valid @RequestBody PublishRequest request) {
        return Result.success(toolService.publishVersion(id, request.getVersionId()));
    }

    @PostMapping("/tools/{id}/unpublish")
    public Result<ToolDetail> unpublish(@PathVariable Long id) {
        return Result.success(toolService.unpublish(id));
    }

    @DeleteMapping("/tools/{toolId}/versions/{versionId}")
    public Result<Void> deleteVersion(@PathVariable Long toolId, @PathVariable Long versionId) {
        toolService.deleteVersion(toolId, versionId);
        return Result.success();
    }

    @PostMapping("/tools/{id}/test")
    public Result<ToolTestResult> test(@PathVariable Long id,
                                       @Valid @RequestBody TestRequest request) {
        if (request.getVersionId() != null) {
            return Result.success(toolService.testVersion(id, request.getVersionId(), request.getArguments()));
        }
        return Result.success(toolService.testLatest(id, request.getArguments()));
    }

    @Data
    public static class PublishRequest {
        private Long versionId;
    }

    @Data
    public static class TestRequest {
        private Long versionId;
        private Map<String, Object> arguments;
    }
}
