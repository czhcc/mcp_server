package com.trs.controller;

import com.trs.entity.Endpoint;
import com.trs.service.EndpointService;
import com.trs.service.dto.EndpointTestResult;
import com.trs.util.Result;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 端点配置控制器
 *
 * @author czh
 * @since 2026-08-10
 */
@RestController
@RequestMapping("/api/endpoints")
@RequiredArgsConstructor
@Slf4j
public class EndpointController {

    private final EndpointService endpointService;

    @GetMapping
    public Result<List<Endpoint>> list() {
        return Result.success(endpointService.findAll());
    }

    @GetMapping("/{id}")
    public Result<Endpoint> getById(@PathVariable Long id) {
        return endpointService.findById(id)
                .map(Result::success)
                .orElse(Result.error(com.trs.constant.ResultCode.ENDPOINT_NOT_FOUND));
    }

    @PostMapping
    public Result<Endpoint> create(@Valid @RequestBody EndpointRequest request) {
        Endpoint endpoint = new Endpoint();
        endpoint.setName(request.getName());
        endpoint.setPath(request.getPath());
        endpoint.setDescription(request.getDescription());
        return Result.success(endpointService.create(endpoint));
    }

    @PutMapping("/{id}")
    public Result<Endpoint> update(@PathVariable Long id, @Valid @RequestBody EndpointRequest request) {
        Endpoint endpoint = new Endpoint();
        endpoint.setName(request.getName());
        endpoint.setPath(request.getPath());
        endpoint.setDescription(request.getDescription());
        return Result.success(endpointService.update(id, endpoint));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        endpointService.delete(id);
        return Result.success();
    }

    @PostMapping("/{id}/publish")
    public Result<Endpoint> publish(@PathVariable Long id) {
        return Result.success(endpointService.publish(id));
    }

    @PostMapping("/{id}/stop")
    public Result<Endpoint> stop(@PathVariable Long id) {
        return Result.success(endpointService.stop(id));
    }

    @PostMapping("/{id}/test")
    public Result<EndpointTestResult> test(@PathVariable Long id) {
        return Result.success(endpointService.test(id));
    }

    @Data
    public static class EndpointRequest {
        @NotBlank(message = "端点名称不能为空")
        private String name;

        @NotBlank(message = "端点路径不能为空")
        @Pattern(regexp = "^/[a-zA-Z0-9/_-]+$", message = "路径必须以/开头，不能包含/mcp前缀")
        private String path;

        private String description;
    }
}
