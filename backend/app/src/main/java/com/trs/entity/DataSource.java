package com.trs.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * 数据源配置实体类
 *
 * @author czh
 * @since 2026-08-24
 */
@Entity
@Table(name = "data_sources")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DataSource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "jdbc_url", length = 2000)
    private String jdbcUrl;

    @Column(name = "driver_class_name", length = 255)
    private String driverClassName;

    /**
     * 兼容旧版数据表的主机字段，不再通过接口暴露。
     */
    @JsonIgnore
    @Column(nullable = false, length = 255)
    private String host;

    /**
     * 兼容旧版数据表的端口字段，不再通过接口暴露。
     */
    @JsonIgnore
    @Column(nullable = false)
    private Integer port;

    /**
     * 兼容旧版数据表的数据库名字段，不再通过接口暴露。
     */
    @JsonIgnore
    @Column(name = "database_name", nullable = false, length = 255)
    private String databaseName;

    /**
     * 兼容旧版数据表的JDBC参数字段，不再通过接口暴露。
     */
    @JsonIgnore
    @Column(name = "jdbc_params", length = 1000)
    private String jdbcParams;

    @Column(nullable = false, length = 100)
    private String username;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(name = "driver_path", length = 500)
    private String driverPath;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        initializeLegacyColumns();
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @PostLoad
    protected void applyLegacyConfiguration() {
        if ((jdbcUrl == null || jdbcUrl.isBlank()) && host != null && port != null && databaseName != null) {
            String protocol = detectLegacyProtocol();
            StringBuilder url = new StringBuilder(protocol);
            if (protocol.contains("oracle")) {
                url.append(host).append(":").append(port).append(":").append(databaseName);
            } else if (protocol.contains("sqlite")) {
                url.append(databaseName);
            } else {
                url.append(host).append(":").append(port).append("/").append(databaseName);
            }
            if (jdbcParams != null && !jdbcParams.isBlank()) {
                url.append("?").append(jdbcParams);
            }
            jdbcUrl = url.toString();
        }
        if (driverClassName == null || driverClassName.isBlank()) {
            driverClassName = detectLegacyDriverClassName();
        }
    }

    private void initializeLegacyColumns() {
        if (host == null) {
            host = "";
        }
        if (port == null) {
            port = 0;
        }
        if (databaseName == null) {
            databaseName = "";
        }
    }

    private String detectLegacyProtocol() {
        String lowerPath = normalizedDriverPath();
        if (lowerPath.contains("postgres")) return "jdbc:postgresql://";
        if (lowerPath.contains("oracle")) return "jdbc:oracle:thin:@";
        if (lowerPath.contains("sqlserver") || lowerPath.contains("mssql")) return "jdbc:sqlserver://";
        if (lowerPath.contains("sqlite")) return "jdbc:sqlite:";
        return "jdbc:mysql://";
    }

    private String detectLegacyDriverClassName() {
        String lowerPath = normalizedDriverPath();
        if (lowerPath.contains("postgres")) return "org.postgresql.Driver";
        if (lowerPath.contains("oracle")) return "oracle.jdbc.OracleDriver";
        if (lowerPath.contains("sqlserver") || lowerPath.contains("mssql")) {
            return "com.microsoft.sqlserver.jdbc.SQLServerDriver";
        }
        if (lowerPath.contains("sqlite")) return "org.sqlite.JDBC";
        return "com.mysql.cj.jdbc.Driver";
    }

    private String normalizedDriverPath() {
        return driverPath == null ? "" : driverPath.toLowerCase(Locale.ROOT);
    }
}
