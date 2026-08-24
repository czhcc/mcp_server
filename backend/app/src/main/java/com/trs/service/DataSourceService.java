package com.trs.service;

import com.trs.entity.DataSource;
import com.trs.service.dto.DataSourceTestResult;
import com.trs.service.dto.SqlExecutionResult;

import java.util.List;
import java.util.Optional;

/**
 * 数据源服务接口
 *
 * @author czh
 * @since 2026-08-24
 */
public interface DataSourceService {

    List<DataSource> findAll();

    Optional<DataSource> findById(Long id);

    DataSource create(DataSource ds);

    DataSource update(Long id, DataSource ds);

    void delete(Long id);

    DataSourceTestResult testConnection(Long id);

    SqlExecutionResult executeSql(Long id, String sql);
}
