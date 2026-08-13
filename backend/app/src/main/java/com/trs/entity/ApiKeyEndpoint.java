package com.trs.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

/**
 * API Key 与 Endpoint 关联实体
 *
 * @author czh
 * @since 2026-08-13
 */
@Entity
@Table(name = "api_key_endpoints",
        uniqueConstraints = @UniqueConstraint(columnNames = {"api_key_id", "endpoint_id"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiKeyEndpoint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "api_key_id", nullable = false)
    private Long apiKeyId;

    @Column(name = "endpoint_id", nullable = false)
    private Long endpointId;
}
