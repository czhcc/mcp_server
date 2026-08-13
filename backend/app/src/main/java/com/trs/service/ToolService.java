package com.trs.service;

import com.trs.service.dto.ToolDetail;
import com.trs.service.dto.ToolRequest;
import com.trs.service.dto.ToolTestResult;

import java.util.List;
import java.util.Map;

/**
 * 工具服务接口
 *
 * @author czh
 * @since 2026-08-11
 */
public interface ToolService {

    ToolDetail create(Long endpointId, ToolRequest request);

    ToolDetail update(Long toolId, ToolRequest request);

    void delete(Long toolId);

    List<ToolDetail> findByEndpointId(Long endpointId);

    ToolDetail findById(Long toolId);

    ToolDetail publishVersion(Long toolId, Long versionId);

    ToolDetail unpublish(Long toolId);

    ToolTestResult testVersion(Long toolId, Long versionId, Map<String, Object> arguments);

    ToolTestResult testLatest(Long toolId, Map<String, Object> arguments);

    void deleteVersion(Long toolId, Long versionId);
}
