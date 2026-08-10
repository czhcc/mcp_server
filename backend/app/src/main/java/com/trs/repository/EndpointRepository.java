package com.trs.repository;

import com.trs.entity.Endpoint;
import com.trs.entity.EndpointStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 端点数据访问层
 *
 * @author czh
 * @since 2026-08-10
 */
@Repository
public interface EndpointRepository extends JpaRepository<Endpoint, Long> {

    /**
     * 根据路径查找端点
     *
     * @param path 端点路径
     * @return 端点对象
     */
    Optional<Endpoint> findByPath(String path);

    /**
     * 检查路径是否已存在
     *
     * @param path 端点路径
     * @return 是否存在
     */
    boolean existsByPath(String path);

    /**
     * 根据状态查找端点列表
     *
     * @param status 状态
     * @return 端点列表
     */
    List<Endpoint> findByStatus(EndpointStatus status);
}
