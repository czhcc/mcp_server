package com.trs.repository;

import com.trs.entity.ToolParam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 工具参数数据访问层
 *
 * @author czh
 * @since 2026-08-11
 */
@Repository
public interface ToolParamRepository extends JpaRepository<ToolParam, Long> {

    List<ToolParam> findByVersionIdOrderBySortOrderAsc(Long versionId);

    void deleteByVersionId(Long versionId);
}
