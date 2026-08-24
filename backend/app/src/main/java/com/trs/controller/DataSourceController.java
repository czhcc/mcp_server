package com.trs.controller;

import com.trs.entity.DataSource;
import com.trs.service.DataSourceService;
import com.trs.service.dto.DataSourceTestResult;
import com.trs.service.dto.SqlExecutionResult;
import com.trs.util.Result;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据源配置控制器
 *
 * @author czh
 * @since 2026-08-24
 */
@RestController
@RequestMapping("/api/datasources")
@RequiredArgsConstructor
@Slf4j
public class DataSourceController {

    private final DataSourceService dataSourceService;

    @GetMapping
    public Result<List<DataSource>> list() {
        return Result.success(dataSourceService.findAll());
    }

    @GetMapping("/{id}")
    public Result<DataSource> getById(@PathVariable Long id) {
        return dataSourceService.findById(id)
                .map(Result::success)
                .orElse(Result.error(com.trs.constant.ResultCode.DATASOURCE_NOT_FOUND));
    }

    @PostMapping
    public Result<DataSource> create(@Valid @RequestBody DataSourceRequest request) {
        DataSource ds = new DataSource();
        ds.setName(request.getName());
        ds.setDescription(request.getDescription());
        ds.setHost(request.getHost());
        ds.setPort(request.getPort());
        ds.setDatabaseName(request.getDatabaseName());
        ds.setUsername(request.getUsername());
        ds.setPassword(request.getPassword());
        ds.setJdbcParams(request.getJdbcParams());
        ds.setDriverPath(request.getDriverPath());
        return Result.success(dataSourceService.create(ds));
    }

    @PutMapping("/{id}")
    public Result<DataSource> update(@PathVariable Long id, @Valid @RequestBody DataSourceRequest request) {
        DataSource ds = new DataSource();
        ds.setName(request.getName());
        ds.setDescription(request.getDescription());
        ds.setHost(request.getHost());
        ds.setPort(request.getPort());
        ds.setDatabaseName(request.getDatabaseName());
        ds.setUsername(request.getUsername());
        ds.setPassword(request.getPassword());
        ds.setJdbcParams(request.getJdbcParams());
        ds.setDriverPath(request.getDriverPath());
        return Result.success(dataSourceService.update(id, ds));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        dataSourceService.delete(id);
        return Result.success();
    }

    @PostMapping("/{id}/test")
    public Result<DataSourceTestResult> test(@PathVariable Long id) {
        return Result.success(dataSourceService.testConnection(id));
    }

    @PostMapping("/{id}/execute")
    public Result<SqlExecutionResult> execute(@PathVariable Long id, @RequestBody ExecuteRequest request) {
        if (request.getSql() == null || request.getSql().isBlank()) {
            return Result.error(com.trs.constant.ResultCode.BAD_REQUEST, "SQL语句不能为空");
        }
        return Result.success(dataSourceService.executeSql(id, request.getSql()));
    }

    @Data
    public static class DataSourceRequest {
        @NotBlank(message = "数据源名称不能为空")
        private String name;

        private String description;

        @NotBlank(message = "主机不能为空")
        private String host;

        @NotNull(message = "端口不能为空")
        private Integer port;

        @NotBlank(message = "数据库名不能为空")
        private String databaseName;

        @NotBlank(message = "用户名不能为空")
        private String username;

        @NotBlank(message = "密码不能为空")
        private String password;

        private String jdbcParams;

        private String driverPath;
    }

    @Data
    public static class ExecuteRequest {
        private String sql;
    }
}
