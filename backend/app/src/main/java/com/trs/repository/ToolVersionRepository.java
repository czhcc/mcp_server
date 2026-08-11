package com.trs.repository;

import com.trs.entity.ToolVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 工具版本数据访问层
 *
 * @author czh
 * @since 2026-08-11
 */
@Repository
public interface ToolVersionRepository extends JpaRepository<ToolVersion, Long> {

    List<ToolVersion> findByToolIdOrderByVersionNumberDesc(Long toolId);

    Optional<ToolVersion> findTopByToolIdOrderByVersionNumberDesc(Long toolId);

    Optional<ToolVersion> findByToolIdAndVersionNumber(Long toolId, Integer versionNumber);
}
