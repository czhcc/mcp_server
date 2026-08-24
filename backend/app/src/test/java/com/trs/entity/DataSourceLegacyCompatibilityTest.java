package com.trs.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 数据源旧配置兼容测试。
 *
 * @author czhcc
 * @since 2026-08-24
 */
class DataSourceLegacyCompatibilityTest {

    /**
     * 验证旧版PostgreSQL字段可转换为新版连接配置。
     */
    @Test
    void shouldConvertLegacyPostgresqlConfiguration() {
        DataSource dataSource = DataSource.builder()
                .host("192.168.31.112")
                .port(5432)
                .databaseName("workflow_db")
                .username("postgres")
                .password("secret")
                .jdbcParams("sslmode=disable")
                .driverPath("D:/drivers/postgresql-42.7.4.jar")
                .build();

        dataSource.applyLegacyConfiguration();

        assertThat(dataSource.getJdbcUrl())
                .isEqualTo("jdbc:postgresql://192.168.31.112:5432/workflow_db?sslmode=disable");
        assertThat(dataSource.getDriverClassName()).isEqualTo("org.postgresql.Driver");
    }

    /**
     * 验证新版数据源写入旧表时会补齐旧版非空列。
     */
    @Test
    void shouldInitializeRequiredLegacyColumnsBeforeInsert() {
        DataSource dataSource = DataSource.builder()
                .jdbcUrl("jdbc:postgresql://localhost:5432/sample")
                .driverClassName("org.postgresql.Driver")
                .username("postgres")
                .password("secret")
                .build();

        dataSource.onCreate();

        assertThat(dataSource.getHost()).isEmpty();
        assertThat(dataSource.getPort()).isZero();
        assertThat(dataSource.getDatabaseName()).isEmpty();
    }
}
