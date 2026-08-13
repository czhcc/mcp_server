package com.trs.service.impl;

import com.trs.constant.ResultCode;
import com.trs.entity.ApiKey;
import com.trs.entity.ApiKeyEndpoint;
import com.trs.entity.Endpoint;
import com.trs.exception.BusinessException;
import com.trs.repository.ApiKeyEndpointRepository;
import com.trs.repository.ApiKeyRepository;
import com.trs.repository.EndpointRepository;
import com.trs.service.ApiKeyService;
import com.trs.service.dto.ApiKeyDetail;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * API Key 服务实现类
 *
 * @author czh
 * @since 2026-08-13
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ApiKeyServiceImpl implements ApiKeyService {

    private static final String KEY_PREFIX = "mcp-";
    private static final int KEY_LENGTH = 48;

    private final ApiKeyRepository apiKeyRepository;
    private final ApiKeyEndpointRepository apiKeyEndpointRepository;
    private final EndpointRepository endpointRepository;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    @Transactional
    public ApiKeyDetail create(String name, String description, List<Long> endpointIds) {
        String generatedKey = generateUniqueKey();

        ApiKey apiKey = ApiKey.builder()
                .name(name)
                .description(description)
                .apiKey(generatedKey)
                .enabled(true)
                .build();
        apiKey = apiKeyRepository.save(apiKey);

        if (endpointIds != null && !endpointIds.isEmpty()) {
            replaceEndpoints(apiKey.getId(), endpointIds);
        }

        log.info("API Key created: id={}, name={}", apiKey.getId(), name);
        return buildDetail(apiKey);
    }

    @Override
    @Transactional
    public ApiKeyDetail update(Long id, String name, String description,
                                Boolean enabled, LocalDateTime expiresAt) {
        ApiKey apiKey = apiKeyRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.API_KEY_NOT_FOUND));

        if (name != null && !name.equals(apiKey.getName())
                && apiKeyRepository.findAll().stream()
                        .anyMatch(k -> name.equals(k.getName()) && !id.equals(k.getId()))) {
            throw new BusinessException(ResultCode.API_KEY_NAME_CONFLICT);
        }

        if (name != null) apiKey.setName(name);
        if (description != null) apiKey.setDescription(description);
        if (enabled != null) apiKey.setEnabled(enabled);
        apiKey.setExpiresAt(expiresAt);

        apiKey = apiKeyRepository.save(apiKey);
        log.info("API Key updated: id={}", id);
        return buildDetail(apiKey);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ApiKey apiKey = apiKeyRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.API_KEY_NOT_FOUND));

        apiKeyEndpointRepository.deleteByApiKeyId(id);
        apiKeyRepository.delete(apiKey);
        log.info("API Key deleted: id={}", id);
    }

    @Override
    public List<ApiKeyDetail> findAll() {
        return apiKeyRepository.findAll().stream()
                .map(this::buildDetail)
                .collect(Collectors.toList());
    }

    @Override
    public ApiKeyDetail findById(Long id) {
        ApiKey apiKey = apiKeyRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.API_KEY_NOT_FOUND));
        return buildDetail(apiKey);
    }

    @Override
    @Transactional
    public ApiKeyDetail updateEndpoints(Long id, List<Long> endpointIds) {
        ApiKey apiKey = apiKeyRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.API_KEY_NOT_FOUND));

        apiKeyEndpointRepository.deleteByApiKeyId(id);
        replaceEndpoints(id, endpointIds);

        log.info("API Key endpoints updated: id={}, endpoints={}", id, endpointIds);
        return buildDetail(apiKey);
    }

    @Override
    public boolean validate(String rawKey, String endpointPath) {
        ApiKey apiKey = apiKeyRepository.findByApiKey(rawKey).orElse(null);
        if (apiKey == null) return false;
        if (!Boolean.TRUE.equals(apiKey.getEnabled())) return false;
        if (apiKey.getExpiresAt() != null && apiKey.getExpiresAt().isBefore(LocalDateTime.now())) {
            return false;
        }

        List<ApiKeyEndpoint> links = apiKeyEndpointRepository.findByApiKeyId(apiKey.getId());
        for (ApiKeyEndpoint link : links) {
            Endpoint ep = endpointRepository.findById(link.getEndpointId()).orElse(null);
            if (ep != null && ("/mcp" + ep.getPath()).equals(endpointPath)) {
                return true;
            }
        }
        return false;
    }

    private void replaceEndpoints(Long apiKeyId, List<Long> endpointIds) {
        if (endpointIds == null || endpointIds.isEmpty()) return;
        List<ApiKeyEndpoint> links = new ArrayList<>();
        for (Long epId : endpointIds) {
            if (!endpointRepository.existsById(epId)) {
                throw new BusinessException(ResultCode.ENDPOINT_NOT_FOUND);
            }
            links.add(ApiKeyEndpoint.builder()
                    .apiKeyId(apiKeyId)
                    .endpointId(epId)
                    .build());
        }
        apiKeyEndpointRepository.saveAll(links);
    }

    private String generateUniqueKey() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder(KEY_PREFIX);
        for (int i = 0; i < KEY_LENGTH; i++) {
            sb.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }

    private ApiKeyDetail buildDetail(ApiKey apiKey) {
        List<ApiKeyEndpoint> links = apiKeyEndpointRepository.findByApiKeyId(apiKey.getId());
        List<ApiKeyDetail.EndpointInfo> endpointInfos = links.stream()
                .map(link -> endpointRepository.findById(link.getEndpointId())
                        .map(ep -> ApiKeyDetail.EndpointInfo.builder()
                                .id(ep.getId())
                                .name(ep.getName())
                                .path(ep.getPath())
                                .build())
                        .orElse(null))
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());

        return ApiKeyDetail.builder()
                .id(apiKey.getId())
                .name(apiKey.getName())
                .description(apiKey.getDescription())
                .apiKey(apiKey.getApiKey())
                .enabled(apiKey.getEnabled())
                .expiresAt(apiKey.getExpiresAt())
                .createdAt(apiKey.getCreatedAt())
                .updatedAt(apiKey.getUpdatedAt())
                .endpoints(endpointInfos)
                .build();
    }
}
