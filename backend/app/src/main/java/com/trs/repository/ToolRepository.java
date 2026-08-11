package com.trs.repository;

import com.trs.entity.Tool;
import com.trs.entity.ToolStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 工具数据访问层
 *
 * @author czh
 * @since 2026-08-11
 */
@Repository
public interface ToolRepository extends JpaRepository<Tool, Long> {

    List<Tool> findByEndpointId(Long endpointId);

    List<Tool> findByEndpointIdAndStatus(Long endpointId, ToolStatus status);

    Optional<Tool> findByEndpointIdAndName(Long endpointId, String name);

    boolean existsByEndpointIdAndName(Long endpointId, String name);

    List<Tool> findByStatus(ToolStatus status);
}
