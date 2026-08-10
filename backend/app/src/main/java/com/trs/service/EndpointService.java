package com.trs.service;

import com.trs.entity.Endpoint;
import com.trs.service.dto.EndpointTestResult;

import java.util.List;
import java.util.Optional;

/**
 * 端点服务接口
 *
 * @author czh
 * @since 2026-08-10
 */
public interface EndpointService {

    /**
     * 创建端点
     *
     * @param endpoint 端点信息
     * @return 创建的端点
     */
    Endpoint create(Endpoint endpoint);

    /**
     * 更新端点
     *
     * @param id       端点ID
     * @param endpoint 端点信息
     * @return 更新后的端点
     */
    Endpoint update(Long id, Endpoint endpoint);

    /**
     * 删除端点
     *
     * @param id 端点ID
     */
    void delete(Long id);

    /**
     * 查找所有端点
     *
     * @return 端点列表
     */
    List<Endpoint> findAll();

    /**
     * 根据ID查找端点
     *
     * @param id 端点ID
     * @return 端点
     */
    Optional<Endpoint> findById(Long id);

    /**
     * 发布端点：挂载到MCP服务
     *
     * @param id 端点ID
     * @return 发布后的端点
     */
    Endpoint publish(Long id);

    /**
     * 停止端点：从MCP服务移除
     *
     * @param id 端点ID
     * @return 停止后的端点
     */
    Endpoint stop(Long id);

    /**
     * 测试端点：以MCP客户端身份连接并获取工具集
     *
     * @param id 端点ID
     * @return 测试结果，包含工具列表
     */
    EndpointTestResult test(Long id);
}
