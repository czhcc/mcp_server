package com.trs.repository;

import com.trs.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * API Key 数据访问层
 *
 * @author czh
 * @since 2026-08-13
 */
@Repository
public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

    Optional<ApiKey> findByApiKey(String apiKey);

    boolean existsByApiKey(String apiKey);
}
