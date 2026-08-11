package com.trs.service.impl;

import com.trs.constant.ResultCode;
import com.trs.entity.Endpoint;
import com.trs.entity.EndpointStatus;
import com.trs.entity.Tool;
import com.trs.entity.ToolParam;
import com.trs.entity.ToolStatus;
import com.trs.entity.ToolVersion;
import com.trs.exception.BusinessException;
import com.trs.mcp.McpClientTester;
import com.trs.mcp.McpEndpointRegistry;
import com.trs.repository.EndpointRepository;
import com.trs.repository.ToolParamRepository;
import com.trs.repository.ToolRepository;
import com.trs.repository.ToolVersionRepository;
import com.trs.service.EndpointService;
import com.trs.service.dto.EndpointTestResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 端点服务实现类
 * <p>
 * 用户配置的路径不含 {@code /mcp} 前缀（如 {@code /search}），
 * 实际注册到MCP服务时自动拼接为 {@code /mcp/search}。
 *
 * @author czh
 * @since 2026-08-10
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EndpointServiceImpl implements EndpointService {

    private static final String MCP_PREFIX = "/mcp";

    private final EndpointRepository endpointRepository;
    private final McpEndpointRegistry mcpEndpointRegistry;
    private final McpClientTester mcpClientTester;
    private final ToolRepository toolRepository;
    private final ToolVersionRepository toolVersionRepository;
    private final ToolParamRepository toolParamRepository;

    private String toMcpPath(String configuredPath) {
        return MCP_PREFIX + configuredPath;
    }

    private void validatePath(String path) {
        if (path != null && path.startsWith("/mcp")) {
            throw new BusinessException(ResultCode.ENDPOINT_PATH_CONFLICT,
                    "路径不能以/mcp开头，系统会自动添加/mcp前缀");
        }
    }

    @Override
    @Transactional
    public Endpoint create(Endpoint endpoint) {
        validatePath(endpoint.getPath());
        if (endpointRepository.existsByPath(endpoint.getPath())) {
            throw new BusinessException(ResultCode.ENDPOINT_PATH_CONFLICT,
                    "端点路径已存在: " + endpoint.getPath());
        }
        endpoint.setStatus(EndpointStatus.DRAFT);
        Endpoint saved = endpointRepository.save(endpoint);
        log.info("Endpoint created: id={}, path={}", saved.getId(), saved.getPath());
        return saved;
    }

    @Override
    @Transactional
    public Endpoint update(Long id, Endpoint endpoint) {
        validatePath(endpoint.getPath());
        Endpoint existing = endpointRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.ENDPOINT_NOT_FOUND));

        if (!existing.getPath().equals(endpoint.getPath())
                && endpointRepository.existsByPath(endpoint.getPath())) {
            throw new BusinessException(ResultCode.ENDPOINT_PATH_CONFLICT,
                    "端点路径已存在: " + endpoint.getPath());
        }

        existing.setName(endpoint.getName());
        existing.setPath(endpoint.getPath());
        existing.setDescription(endpoint.getDescription());

        Endpoint saved = endpointRepository.save(existing);
        log.info("Endpoint updated: id={}, path={}", saved.getId(), saved.getPath());
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Endpoint existing = endpointRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.ENDPOINT_NOT_FOUND));

        if (existing.getStatus() == EndpointStatus.PUBLISHED) {
            mcpEndpointRegistry.stop(toMcpPath(existing.getPath()));
        }

        endpointRepository.deleteById(id);
        log.info("Endpoint deleted: id={}", id);
    }

    @Override
    public List<Endpoint> findAll() {
        return endpointRepository.findAll();
    }

    @Override
    public Optional<Endpoint> findById(Long id) {
        return endpointRepository.findById(id);
    }

    @Override
    @Transactional
    public Endpoint publish(Long id) {
        Endpoint existing = endpointRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.ENDPOINT_NOT_FOUND));

        if (existing.getStatus() == EndpointStatus.PUBLISHED) {
            throw new BusinessException(ResultCode.ENDPOINT_ALREADY_PUBLISHED);
        }

        List<Tool> publishedTools = toolRepository.findByEndpointIdAndStatus(id, ToolStatus.PUBLISHED);

        Map<Long, ToolVersion> publishedVersions = new HashMap<>();
        Map<Long, List<ToolParam>> paramsByVersion = new HashMap<>();

        for (Tool tool : publishedTools) {
            if (tool.getPublishedVersionId() == null) continue;
            toolVersionRepository.findById(tool.getPublishedVersionId())
                    .ifPresent(version -> {
                        publishedVersions.put(version.getId(), version);
                        paramsByVersion.put(version.getId(),
                                toolParamRepository.findByVersionIdOrderBySortOrderAsc(version.getId()));
                    });
        }

        mcpEndpointRegistry.publish(
                toMcpPath(existing.getPath()),
                existing.getName(),
                existing.getDescription(),
                publishedTools,
                publishedVersions,
                paramsByVersion);

        existing.setStatus(EndpointStatus.PUBLISHED);

        Endpoint saved = endpointRepository.save(existing);
        log.info("Endpoint published: id={}, path={}, tools={}",
                saved.getId(), saved.getPath(), publishedTools.size());
        return saved;
    }

    @Override
    @Transactional
    public Endpoint stop(Long id) {
        Endpoint existing = endpointRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.ENDPOINT_NOT_FOUND));

        if (existing.getStatus() != EndpointStatus.PUBLISHED) {
            throw new BusinessException(ResultCode.ENDPOINT_NOT_PUBLISHED);
        }

        mcpEndpointRegistry.stop(toMcpPath(existing.getPath()));
        existing.setStatus(EndpointStatus.STOPPED);

        Endpoint saved = endpointRepository.save(existing);
        log.info("Endpoint stopped: id={}, path={}", saved.getId(), saved.getPath());
        return saved;
    }

    @Override
    public EndpointTestResult test(Long id) {
        Endpoint existing = endpointRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.ENDPOINT_NOT_FOUND));

        if (existing.getStatus() != EndpointStatus.PUBLISHED) {
            return EndpointTestResult.builder()
                    .success(false)
                    .mcpUrl(MCP_PREFIX + existing.getPath())
                    .errorMessage("端点未发布，请先发布后再测试")
                    .tools(List.of())
                    .build();
        }

        return mcpClientTester.test(toMcpPath(existing.getPath()));
    }
}
