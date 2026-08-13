package com.trs.repository;

import com.trs.entity.ToolCallLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

/**
 * 工具调用日志数据访问层
 *
 * @author czh
 * @since 2026-08-13
 */
@Repository
public interface ToolCallLogRepository extends JpaRepository<ToolCallLog, Long> {

    /**
     * 多条件分页查询日志
     *
     * @param endpointId 端点ID（可选）
     * @param toolName   工具名称（可选）
     * @param success    成功/失败（可选）
     * @param startTime  开始时间（可选）
     * @param endTime    结束时间（可选）
     * @param pageable   分页参数
     * @return 日志分页结果
     */
    @Query("SELECT l FROM ToolCallLog l WHERE " +
            "(:endpointId IS NULL OR l.endpointId = :endpointId) AND " +
            "(:toolName IS NULL OR l.toolName = :toolName) AND " +
            "(:success IS NULL OR l.success = :success) AND " +
            "(:startTime IS NULL OR l.createdAt >= :startTime) AND " +
            "(:endTime IS NULL OR l.createdAt <= :endTime) " +
            "ORDER BY l.createdAt DESC")
    Page<ToolCallLog> findByFilters(
            @Param("endpointId") Long endpointId,
            @Param("toolName") String toolName,
            @Param("success") Boolean success,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);
}
