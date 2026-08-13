package com.trs.service;

import com.trs.service.dto.ApiKeyDetail;

import java.util.List;

/**
 * API Key 服务接口
 *
 * @author czh
 * @since 2026-08-13
 */
public interface ApiKeyService {

    ApiKeyDetail create(String name, String description, List<Long> endpointIds);

    ApiKeyDetail update(Long id, String name, String description,
                        Boolean enabled, java.time.LocalDateTime expiresAt);

    void delete(Long id);

    List<ApiKeyDetail> findAll();

    ApiKeyDetail findById(Long id);

    ApiKeyDetail updateEndpoints(Long id, List<Long> endpointIds);

    boolean validate(String apiKey, String endpointPath);
}
