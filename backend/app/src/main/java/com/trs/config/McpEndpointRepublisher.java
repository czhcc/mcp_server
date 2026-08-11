package com.trs.config;

import com.trs.entity.Endpoint;
import com.trs.entity.EndpointStatus;
import com.trs.repository.EndpointRepository;
import com.trs.service.EndpointService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 应用启动时自动重新发布所有状态为 PUBLISHED 的端点
 * <p>
 * MCP 端点的发布状态只存在于内存中，应用重启后丢失。
 * 此组件在应用启动完成后扫描数据库中所有 PUBLISHED 状态的端点并重新发布。
 *
 * @author czh
 * @since 2026-08-11
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Order(100)
public class McpEndpointRepublisher implements ApplicationRunner {

    private final EndpointRepository endpointRepository;
    private final EndpointService endpointService;

    @Override
    public void run(ApplicationArguments args) {
        List<Endpoint> published = endpointRepository.findByStatus(EndpointStatus.PUBLISHED);
        if (published.isEmpty()) {
            log.info("No published endpoints to restore");
            return;
        }

        log.info("Restoring {} published endpoints...", published.size());
        int success = 0;
        int failed = 0;

        for (Endpoint endpoint : published) {
            try {
                endpoint.setStatus(EndpointStatus.STOPPED);
                endpointRepository.save(endpoint);
                endpointService.publish(endpoint.getId());
                success++;
                log.info("Restored endpoint: id={}, path={}", endpoint.getId(), endpoint.getPath());
            } catch (Exception e) {
                failed++;
                log.error("Failed to restore endpoint id={}, path={}: {}",
                        endpoint.getId(), endpoint.getPath(), e.getMessage());
                endpoint.setStatus(EndpointStatus.STOPPED);
                endpointRepository.save(endpoint);
            }
        }

        log.info("Endpoint restore complete: {} success, {} failed", success, failed);
    }
}
