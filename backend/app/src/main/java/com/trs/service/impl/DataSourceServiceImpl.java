package com.trs.service.impl;

import com.trs.constant.ResultCode;
import com.trs.entity.DataSource;
import com.trs.exception.BusinessException;
import com.trs.mcp.JdbcDriverLoader;
import com.trs.repository.DataSourceRepository;
import com.trs.service.DataSourceService;
import com.trs.service.dto.DataSourceTestResult;
import com.trs.service.dto.SqlExecutionResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 数据源服务实现类
 *
 * @author czh
 * @since 2026-08-24
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DataSourceServiceImpl implements DataSourceService {

    private final DataSourceRepository dataSourceRepository;
    private final JdbcDriverLoader jdbcDriverLoader;

    @Override
    public List<DataSource> findAll() {
        return dataSourceRepository.findAll();
    }

    @Override
    public Optional<DataSource> findById(Long id) {
        return dataSourceRepository.findById(id);
    }

    @Override
    @Transactional
    public DataSource create(DataSource ds) {
        if (dataSourceRepository.existsByName(ds.getName())) {
            throw new BusinessException(ResultCode.DATASOURCE_NAME_CONFLICT,
                    "数据源名称已存在: " + ds.getName());
        }
        DataSource saved = dataSourceRepository.save(ds);
        log.info("DataSource created: id={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    @Override
    @Transactional
    public DataSource update(Long id, DataSource ds) {
        DataSource existing = dataSourceRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.DATASOURCE_NOT_FOUND));

        if (!existing.getName().equals(ds.getName())
                && dataSourceRepository.existsByName(ds.getName())) {
            throw new BusinessException(ResultCode.DATASOURCE_NAME_CONFLICT,
                    "数据源名称已存在: " + ds.getName());
        }

        existing.setName(ds.getName());
        existing.setDescription(ds.getDescription());
        existing.setHost(ds.getHost());
        existing.setPort(ds.getPort());
        existing.setDatabaseName(ds.getDatabaseName());
        existing.setUsername(ds.getUsername());
        existing.setPassword(ds.getPassword());
        existing.setJdbcParams(ds.getJdbcParams());
        existing.setDriverPath(ds.getDriverPath());

        DataSource saved = dataSourceRepository.save(existing);
        log.info("DataSource updated: id={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        DataSource existing = dataSourceRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.DATASOURCE_NOT_FOUND));
        dataSourceRepository.deleteById(id);
        log.info("DataSource deleted: id={}, name={}", id, existing.getName());
    }

    @Override
    public DataSourceTestResult testConnection(Long id) {
        DataSource ds = dataSourceRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.DATASOURCE_NOT_FOUND));
        try (Connection conn = jdbcDriverLoader.getConnection(ds)) {
            String dbProduct = conn.getMetaData().getDatabaseProductName();
            String dbVersion = conn.getMetaData().getDatabaseProductVersion();
            return DataSourceTestResult.builder()
                    .success(true)
                    .message("连接成功: " + dbProduct + " " + dbVersion)
                    .build();
        } catch (Exception e) {
            log.warn("DataSource test failed: id={}, error={}", id, e.getMessage());
            return DataSourceTestResult.builder()
                    .success(false)
                    .message("连接失败: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public SqlExecutionResult executeSql(Long id, String sql) {
        DataSource ds = dataSourceRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ResultCode.DATASOURCE_NOT_FOUND));
        long startTime = System.currentTimeMillis();
        try (Connection conn = jdbcDriverLoader.getConnection(ds);
             Statement stmt = conn.createStatement()) {
            boolean hasResultSet = stmt.execute(sql);
            long durationMs = System.currentTimeMillis() - startTime;

            if (hasResultSet) {
                try (ResultSet rs = stmt.getResultSet()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();

                    List<String> columns = new ArrayList<>();
                    for (int i = 1; i <= colCount; i++) {
                        columns.add(meta.getColumnName(i));
                    }

                    List<List<Object>> rows = new ArrayList<>();
                    while (rs.next()) {
                        List<Object> row = new ArrayList<>();
                        for (int i = 1; i <= colCount; i++) {
                            row.add(rs.getObject(i));
                        }
                        rows.add(row);
                    }

                    return SqlExecutionResult.builder()
                            .success(true)
                            .hasResultSet(true)
                            .columns(columns)
                            .rows(rows)
                            .affectedRows(-1)
                            .durationMs(durationMs)
                            .build();
                }
            } else {
                return SqlExecutionResult.builder()
                        .success(true)
                        .hasResultSet(false)
                        .affectedRows(stmt.getUpdateCount())
                        .durationMs(durationMs)
                        .build();
            }
        } catch (Exception e) {
            log.warn("SQL execution failed: id={}, error={}", id, e.getMessage());
            return SqlExecutionResult.builder()
                    .success(false)
                    .errorMessage(e.getMessage())
                    .durationMs(System.currentTimeMillis() - startTime)
                    .build();
        }
    }
}
