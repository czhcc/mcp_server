package com.trs.mcp;

import com.trs.entity.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

/**
 * JDBC驱动动态加载器
 * <p>
 * 支持运行时动态加载外部JDBC驱动jar包，若未指定驱动路径则使用应用内部类加载器。
 *
 * @author czh
 * @since 2026-08-24
 */
@Component
@Slf4j
public class JdbcDriverLoader {

    private final Map<String, URLClassLoader> loadedDrivers = new ConcurrentHashMap<>();

    public ClassLoader getDriverClassLoader(String driverPath) {
        if (driverPath == null || driverPath.isBlank()) {
            return Thread.currentThread().getContextClassLoader();
        }
        return loadedDrivers.computeIfAbsent(driverPath, path -> {
            try {
                File jarFile = new File(path);
                if (!jarFile.exists()) {
                    throw new RuntimeException("Driver jar not found: " + path);
                }
                URL jarUrl = jarFile.toURI().toURL();
                return new URLClassLoader(new URL[]{jarUrl}, Thread.currentThread().getContextClassLoader());
            } catch (Exception e) {
                throw new RuntimeException("Failed to load driver from: " + path, e);
            }
        });
    }

    public Connection getConnection(DataSource ds) throws SQLException {
        String url = buildJdbcUrl(ds);
        if (ds.getDriverPath() != null && !ds.getDriverPath().isBlank()) {
            String driverClassName = detectDriverClassName(ds.getDriverPath());
            if (driverClassName != null) {
                try {
                    ClassLoader cl = getDriverClassLoader(ds.getDriverPath());
                    Class<?> driverClass = cl.loadClass(driverClassName);
                    java.sql.Driver driver = (java.sql.Driver) driverClass.getDeclaredConstructor().newInstance();
                    Properties props = new Properties();
                    props.setProperty("user", ds.getUsername());
                    props.setProperty("password", ds.getPassword());
                    return driver.connect(url, props);
                } catch (Exception e) {
                    throw new SQLException("Failed to load driver class: " + driverClassName, e);
                }
            }
        }
        return DriverManager.getConnection(url, ds.getUsername(), ds.getPassword());
    }

    private String buildJdbcUrl(DataSource ds) {
        String protocol = detectProtocol(ds.getDriverPath());
        StringBuilder url = new StringBuilder(protocol);
        if (protocol.contains("oracle")) {
            url.append(ds.getHost()).append(":").append(ds.getPort()).append(":").append(ds.getDatabaseName());
        } else if (protocol.contains("sqlite")) {
            url.append(ds.getDatabaseName());
        } else {
            url.append(ds.getHost()).append(":").append(ds.getPort()).append("/").append(ds.getDatabaseName());
        }
        if (ds.getJdbcParams() != null && !ds.getJdbcParams().isBlank()) {
            url.append("?").append(ds.getJdbcParams());
        }
        return url.toString();
    }

    private String detectProtocol(String driverPath) {
        if (driverPath == null || driverPath.isBlank()) {
            return "jdbc:mysql://";
        }
        String lower = driverPath.toLowerCase();
        if (lower.contains("postgres")) return "jdbc:postgresql://";
        if (lower.contains("oracle")) return "jdbc:oracle:thin:@";
        if (lower.contains("sqlserver") || lower.contains("mssql")) return "jdbc:sqlserver://";
        if (lower.contains("sqlite")) return "jdbc:sqlite:";
        return "jdbc:mysql://";
    }

    private String detectDriverClassName(String driverPath) {
        if (driverPath == null) return null;
        String lower = driverPath.toLowerCase();
        if (lower.contains("mysql")) return "com.mysql.cj.jdbc.Driver";
        if (lower.contains("postgres")) return "org.postgresql.Driver";
        if (lower.contains("oracle")) return "oracle.jdbc.OracleDriver";
        if (lower.contains("sqlserver") || lower.contains("mssql")) return "com.microsoft.sqlserver.jdbc.SQLServerDriver";
        if (lower.contains("sqlite")) return "org.sqlite.JDBC";
        return null;
    }
}
