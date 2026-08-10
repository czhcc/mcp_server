package com.trs.service;

import com.trs.constant.ResultCode;
import com.trs.entity.Endpoint;
import com.trs.entity.EndpointStatus;
import com.trs.exception.BusinessException;
import com.trs.mcp.McpEndpointRegistry;
import com.trs.repository.EndpointRepository;
import com.trs.service.impl.EndpointServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 端点服务测试
 *
 * @author czh
 * @since 2026-08-10
 */
@ExtendWith(MockitoExtension.class)
class EndpointServiceImplTest {

    @Mock
    private EndpointRepository endpointRepository;

    @Mock
    private McpEndpointRegistry mcpEndpointRegistry;

    @InjectMocks
    private EndpointServiceImpl endpointService;

    private Endpoint testEndpoint;

    @BeforeEach
    void setUp() {
        testEndpoint = Endpoint.builder()
                .id(1L)
                .name("搜索工具")
                .path("/mcp/search")
                .description("搜索MCP工具")
                .status(EndpointStatus.DRAFT)
                .build();
    }

    @Test
    void shouldCreateEndpoint() {
        when(endpointRepository.existsByPath("/mcp/search")).thenReturn(false);
        when(endpointRepository.save(any(Endpoint.class))).thenReturn(testEndpoint);

        Endpoint result = endpointService.create(testEndpoint);

        assertThat(result.getName()).isEqualTo("搜索工具");
        verify(endpointRepository).save(any(Endpoint.class));
    }

    @Test
    void shouldThrowOnDuplicatePath() {
        when(endpointRepository.existsByPath("/mcp/search")).thenReturn(true);

        assertThatThrownBy(() -> endpointService.create(testEndpoint))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void shouldFindAllEndpoints() {
        when(endpointRepository.findAll()).thenReturn(List.of(testEndpoint));

        List<Endpoint> result = endpointService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPath()).isEqualTo("/mcp/search");
    }

    @Test
    void shouldPublishEndpoint() {
        when(endpointRepository.findById(1L)).thenReturn(Optional.of(testEndpoint));
        when(endpointRepository.save(any(Endpoint.class))).thenAnswer(inv -> inv.getArgument(0));

        Endpoint result = endpointService.publish(1L);

        assertThat(result.getStatus()).isEqualTo(EndpointStatus.PUBLISHED);
        verify(mcpEndpointRegistry).publish("/mcp/search", "搜索工具", "搜索MCP工具");
    }

    @Test
    void shouldThrowWhenPublishingAlreadyPublished() {
        testEndpoint.setStatus(EndpointStatus.PUBLISHED);
        when(endpointRepository.findById(1L)).thenReturn(Optional.of(testEndpoint));

        assertThatThrownBy(() -> endpointService.publish(1L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void shouldStopEndpoint() {
        testEndpoint.setStatus(EndpointStatus.PUBLISHED);
        when(endpointRepository.findById(1L)).thenReturn(Optional.of(testEndpoint));
        when(endpointRepository.save(any(Endpoint.class))).thenAnswer(inv -> inv.getArgument(0));

        Endpoint result = endpointService.stop(1L);

        assertThat(result.getStatus()).isEqualTo(EndpointStatus.STOPPED);
        verify(mcpEndpointRegistry).stop("/mcp/search");
    }

    @Test
    void shouldThrowWhenStoppingUnpublished() {
        testEndpoint.setStatus(EndpointStatus.DRAFT);
        when(endpointRepository.findById(1L)).thenReturn(Optional.of(testEndpoint));

        assertThatThrownBy(() -> endpointService.stop(1L))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void shouldDeleteEndpoint() {
        testEndpoint.setStatus(EndpointStatus.DRAFT);
        when(endpointRepository.findById(1L)).thenReturn(Optional.of(testEndpoint));

        endpointService.delete(1L);

        verify(endpointRepository).deleteById(1L);
    }

    @Test
    void shouldStopMcpBeforeDeletingPublishedEndpoint() {
        testEndpoint.setStatus(EndpointStatus.PUBLISHED);
        when(endpointRepository.findById(1L)).thenReturn(Optional.of(testEndpoint));

        endpointService.delete(1L);

        verify(mcpEndpointRegistry).stop("/mcp/search");
        verify(endpointRepository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenEndpointNotFound() {
        when(endpointRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> endpointService.publish(99L))
                .isInstanceOf(BusinessException.class);
    }
}
