package com.trs.service.impl;

import com.trs.constant.ResultCode;
import com.trs.entity.*;
import com.trs.exception.BusinessException;
import com.trs.mcp.GroovyToolExecutor;
import com.trs.mcp.ScriptResult;
import com.trs.repository.*;
import com.trs.service.EndpointService;
import com.trs.service.ToolService;
import com.trs.service.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 工具服务实现类
 *
 * @author czh
 * @since 2026-08-11
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ToolServiceImpl implements ToolService {

    private final ToolRepository toolRepository;
    private final ToolVersionRepository toolVersionRepository;
    private final ToolParamRepository toolParamRepository;
    private final EndpointRepository endpointRepository;
    private final GroovyToolExecutor groovyToolExecutor;
    private final EndpointService endpointService;

    @Override
    @Transactional
    public ToolDetail create(Long endpointId, ToolRequest request) {
        endpointRepository.findById(endpointId)
                .orElseThrow(() -> new BusinessException(ResultCode.ENDPOINT_NOT_FOUND));

        if (toolRepository.existsByEndpointIdAndName(endpointId, request.getName())) {
            throw new BusinessException(ResultCode.TOOL_NAME_CONFLICT,
                    "工具名称已存在: " + request.getName());
        }

        Tool tool = Tool.builder()
                .endpointId(endpointId)
                .name(request.getName())
                .description(request.getDescription())
                .status(ToolStatus.DRAFT)
                .build();
        tool = toolRepository.save(tool);

        ToolVersion version = createVersion(tool.getId(), 1, request.getScriptContent(), request.getParams());

        return buildDetail(tool, version);
    }

    @Override
    @Transactional
    public ToolDetail update(Long toolId, ToolRequest request) {
        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOOL_NOT_FOUND));

        if (!tool.getName().equals(request.getName())
                && toolRepository.existsByEndpointIdAndName(tool.getEndpointId(), request.getName())) {
            throw new BusinessException(ResultCode.TOOL_NAME_CONFLICT);
        }

        tool.setName(request.getName());
        tool.setDescription(request.getDescription());

        Integer nextVersionNumber = toolVersionRepository
                .findTopByToolIdOrderByVersionNumberDesc(toolId)
                .map(v -> v.getVersionNumber() + 1)
                .orElse(1);

        ToolVersion newVersion = createVersion(toolId, nextVersionNumber,
                request.getScriptContent(), request.getParams());

        if (tool.getStatus() == ToolStatus.PUBLISHED) {
            tool.setStatus(ToolStatus.UPDATED);
        }

        tool = toolRepository.save(tool);
        return buildDetail(tool, newVersion);
    }

    @Override
    @Transactional
    public void delete(Long toolId) {
        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOOL_NOT_FOUND));

        List<ToolVersion> versions = toolVersionRepository.findByToolIdOrderByVersionNumberDesc(toolId);
        for (ToolVersion v : versions) {
            toolParamRepository.deleteByVersionId(v.getId());
        }
        toolVersionRepository.deleteAll(versions);
        toolRepository.delete(tool);

        log.info("Tool deleted: id={}", toolId);
    }

    @Override
    public List<ToolDetail> findByEndpointId(Long endpointId) {
        return toolRepository.findByEndpointId(endpointId).stream()
                .map(this::buildDetail)
                .collect(Collectors.toList());
    }

    @Override
    public ToolDetail findById(Long toolId) {
        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOOL_NOT_FOUND));
        return buildDetail(tool);
    }

    @Override
    @Transactional
    public ToolDetail publishVersion(Long toolId, Long versionId) {
        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOOL_NOT_FOUND));

        ToolVersion version = toolVersionRepository.findById(versionId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOOL_VERSION_NOT_FOUND));

        if (!version.getToolId().equals(toolId)) {
            throw new BusinessException(ResultCode.TOOL_VERSION_NOT_FOUND);
        }

        tool.setPublishedVersionId(versionId);
        tool.setStatus(ToolStatus.PUBLISHED);
        tool = toolRepository.save(tool);

        refreshEndpointIfPublished(tool.getEndpointId());

        log.info("Tool version published: toolId={}, versionId={}", toolId, versionId);
        return buildDetail(tool);
    }

    @Override
    @Transactional
    public ToolDetail unpublish(Long toolId) {
        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOOL_NOT_FOUND));

        tool.setPublishedVersionId(null);
        tool.setStatus(ToolStatus.DRAFT);
        tool = toolRepository.save(tool);

        refreshEndpointIfPublished(tool.getEndpointId());

        log.info("Tool unpublished: toolId={}", toolId);
        return buildDetail(tool);
    }

    private void refreshEndpointIfPublished(Long endpointId) {
        endpointRepository.findById(endpointId).ifPresent(endpoint -> {
            if (endpoint.getStatus() == EndpointStatus.PUBLISHED) {
                try {
                    endpointService.publish(endpointId);
                    log.info("Endpoint re-registered after tool change: id={}", endpointId);
                } catch (Exception e) {
                    log.error("Failed to re-register endpoint {} after tool change: {}",
                            endpointId, e.getMessage());
                }
            }
        });
    }

    @Override
    public ToolTestResult testVersion(Long toolId, Long versionId, Map<String, Object> arguments) {        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOOL_NOT_FOUND));

        ToolVersion version = toolVersionRepository.findById(versionId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOOL_VERSION_NOT_FOUND));

        List<ToolParam> params = toolParamRepository.findByVersionIdOrderBySortOrderAsc(versionId);

        ScriptResult scriptResult = groovyToolExecutor.executeForTest(
                version, params, arguments != null ? arguments : Map.of(), Map.of());

        return ToolTestResult.builder()
                .success(scriptResult.isSuccess())
                .code(scriptResult.getCode())
                .message(scriptResult.getMessage())
                .data(scriptResult.getData())
                .warnings(scriptResult.getWarnings())
                .stdout(scriptResult.getStdout())
                .executedScript(version.getScriptContent())
                .build();
    }

    @Override
    @Transactional
    public void deleteVersion(Long toolId, Long versionId) {
        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOOL_NOT_FOUND));

        ToolVersion version = toolVersionRepository.findById(versionId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOOL_VERSION_NOT_FOUND));

        if (!version.getToolId().equals(toolId)) {
            throw new BusinessException(ResultCode.TOOL_VERSION_NOT_FOUND);
        }

        if (versionId.equals(tool.getPublishedVersionId())) {
            throw new BusinessException(ResultCode.TOOL_VERSION_CANNOT_DELETE_PUBLISHED);
        }

        toolParamRepository.deleteByVersionId(versionId);
        toolVersionRepository.deleteById(versionId);

        List<ToolVersion> remaining = toolVersionRepository.findByToolIdOrderByVersionNumberDesc(toolId);
        if (remaining.isEmpty()) {
            tool.setPublishedVersionId(null);
            if (tool.getStatus() == ToolStatus.PUBLISHED || tool.getStatus() == ToolStatus.UPDATED) {
                tool.setStatus(ToolStatus.DRAFT);
            }
            toolRepository.save(tool);
        }

        log.info("Tool version deleted: toolId={}, versionId={}", toolId, versionId);
    }

    @Override
    public ToolTestResult testLatest(Long toolId, Map<String, Object> arguments) {
        Tool tool = toolRepository.findById(toolId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOOL_NOT_FOUND));

        ToolVersion latest = toolVersionRepository
                .findTopByToolIdOrderByVersionNumberDesc(toolId)
                .orElseThrow(() -> new BusinessException(ResultCode.TOOL_VERSION_NOT_FOUND));

        return testVersion(toolId, latest.getId(), arguments);
    }

    private ToolVersion createVersion(Long toolId, Integer versionNumber,
                                       String scriptContent, List<ToolRequest.ToolParamRequest> params) {
        ToolVersion version = ToolVersion.builder()
                .toolId(toolId)
                .versionNumber(versionNumber)
                .scriptContent(scriptContent != null ? scriptContent : "")
                .build();
        version = toolVersionRepository.save(version);

        if (params != null && !params.isEmpty()) {
            List<ToolParam> paramEntities = new ArrayList<>();
            for (int i = 0; i < params.size(); i++) {
                ToolRequest.ToolParamRequest p = params.get(i);
                paramEntities.add(ToolParam.builder()
                        .versionId(version.getId())
                        .name(p.getName())
                        .description(p.getDescription())
                        .dataType(p.getDataType() != null ? p.getDataType() : "string")
                        .required(p.getRequired() != null ? p.getRequired() : false)
                        .sortOrder(p.getSortOrder() != null ? p.getSortOrder() : i)
                        .build());
            }
            toolParamRepository.saveAll(paramEntities);
        }

        return version;
    }

    private ToolDetail buildDetail(Tool tool) {
        List<ToolVersion> versions = toolVersionRepository.findByToolIdOrderByVersionNumberDesc(tool.getId());
        ToolVersion latest = versions.isEmpty() ? null : versions.get(0);
        return buildDetail(tool, latest, versions);
    }

    private ToolDetail buildDetail(Tool tool, ToolVersion latest) {
        List<ToolVersion> versions = toolVersionRepository.findByToolIdOrderByVersionNumberDesc(tool.getId());
        return buildDetail(tool, latest != null ? latest : (versions.isEmpty() ? null : versions.get(0)), versions);
    }

    private ToolDetail buildDetail(Tool tool, ToolVersion latest, List<ToolVersion> versions) {
        List<ToolDetail.VersionInfo> versionInfos = versions.stream()
                .map(v -> {
                    List<ToolParam> params = toolParamRepository.findByVersionIdOrderBySortOrderAsc(v.getId());
                    return toVersionInfo(v, params);
                })
                .collect(Collectors.toList());

        ToolDetail.VersionInfo latestInfo = latest != null
                ? toVersionInfo(latest, toolParamRepository.findByVersionIdOrderBySortOrderAsc(latest.getId()))
                : null;

        return ToolDetail.builder()
                .id(tool.getId())
                .endpointId(tool.getEndpointId())
                .name(tool.getName())
                .description(tool.getDescription())
                .status(tool.getStatus().name())
                .publishedVersionId(tool.getPublishedVersionId())
                .createdAt(tool.getCreatedAt())
                .updatedAt(tool.getUpdatedAt())
                .versions(versionInfos)
                .latestVersion(latestInfo)
                .build();
    }

    private ToolDetail.VersionInfo toVersionInfo(ToolVersion version, List<ToolParam> params) {
        List<ToolDetail.ParamInfo> paramInfos = params.stream()
                .map(p -> ToolDetail.ParamInfo.builder()
                        .id(p.getId())
                        .name(p.getName())
                        .description(p.getDescription())
                        .dataType(p.getDataType())
                        .required(p.getRequired())
                        .sortOrder(p.getSortOrder())
                        .build())
                .collect(Collectors.toList());

        return ToolDetail.VersionInfo.builder()
                .id(version.getId())
                .versionNumber(version.getVersionNumber())
                .scriptContent(version.getScriptContent())
                .createdAt(version.getCreatedAt())
                .params(paramInfos)
                .build();
    }
}
