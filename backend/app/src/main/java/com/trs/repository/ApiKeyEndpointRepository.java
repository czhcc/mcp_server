package com.trs.repository;

import com.trs.entity.ApiKeyEndpoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * API Key 与 Endpoint 关联数据访问层
 *
 * @author czh
 * @since 2026-08-13
 */
@Repository
public interface ApiKeyEndpointRepository extends JpaRepository<ApiKeyEndpoint, Long> {

    List<ApiKeyEndpoint> findByApiKeyId(Long apiKeyId);

    void deleteByApiKeyId(Long apiKeyId);

    boolean existsByApiKeyIdAndEndpointId(Long apiKeyId, Long endpointId);
}
