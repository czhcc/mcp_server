package com.trs.mcp;

import com.trs.entity.DataSource;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;
import java.sql.Driver;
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
public class JdbcDriverLoader implements AutoCloseable {

    private final Map<String, URLClassLoader> loadedDrivers = new ConcurrentHashMap<>();

    /**
     * 获取外部JDBC驱动类加载器。
     *
     * @param driverPath JDBC驱动JAR文件路径
     * @return 对应JAR文件的类加载器
     */
    public ClassLoader getDriverClassLoader(String driverPath) {
        if (driverPath == null || driverPath.isBlank()) {
            return Thread.currentThread().getContextClassLoader();
        }
        return loadedDrivers.computeIfAbsent(driverPath, path -> {
            try {
                File jarFile = new File(path);
                if (!jarFile.isFile()) {
                    throw new RuntimeException("Driver jar not found: " + path);
                }
                URL jarUrl = jarFile.toURI().toURL();
                return new URLClassLoader(new URL[]{jarUrl}, Thread.currentThread().getContextClassLoader());
            } catch (Exception e) {
                throw new RuntimeException("Failed to load driver from: " + path, e);
            }
        });
    }

    /**
     * 根据数据源配置建立JDBC连接。
     * <p>
     * 配置driverPath时从指定JAR动态加载驱动；未配置时从应用类路径加载驱动。
     *
     * @param ds 数据源配置
     * @return 已建立的JDBC连接
     * @throws SQLException 驱动加载或连接失败时抛出
     */
    public Connection getConnection(DataSource ds) throws SQLException {
        validateConfiguration(ds);
        if (ds.getDriverPath() == null || ds.getDriverPath().isBlank()) {
            return connectWithClasspathDriver(ds);
        }
        return connectWithExternalDriver(ds);
    }

    private Connection connectWithClasspathDriver(DataSource ds) throws SQLException {
        try {
            Class.forName(ds.getDriverClassName(), true, Thread.currentThread().getContextClassLoader());
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver class not found on application classpath: "
                    + ds.getDriverClassName(), e);
        }
        return DriverManager.getConnection(ds.getJdbcUrl(), connectionProperties(ds));
    }

    private Connection connectWithExternalDriver(DataSource ds) throws SQLException {
        try {
            ClassLoader classLoader = getDriverClassLoader(ds.getDriverPath());
            Class<?> driverClass = Class.forName(ds.getDriverClassName(), true, classLoader);
            if (!Driver.class.isAssignableFrom(driverClass)) {
                throw new SQLException("Configured class does not implement java.sql.Driver: "
                        + ds.getDriverClassName());
            }
            Driver driver = (Driver) driverClass.getDeclaredConstructor().newInstance();
            Connection connection = driver.connect(ds.getJdbcUrl(), connectionProperties(ds));
            if (connection == null) {
                throw new SQLException("Driver " + ds.getDriverClassName()
                        + " does not accept JDBC URL: " + ds.getJdbcUrl());
            }
            return connection;
        } catch (SQLException e) {
            throw e;
        } catch (Exception e) {
            throw new SQLException("Failed to load driver class " + ds.getDriverClassName()
                    + " from: " + ds.getDriverPath() + ". " + rootCauseMessage(e), e);
        }
    }

    private Properties connectionProperties(DataSource ds) {
        Properties properties = new Properties();
        if (ds.getUsername() != null) {
            properties.setProperty("user", ds.getUsername());
        }
        if (ds.getPassword() != null) {
            properties.setProperty("password", ds.getPassword());
        }
        return properties;
    }

    private void validateConfiguration(DataSource ds) throws SQLException {
        if (ds.getJdbcUrl() == null || ds.getJdbcUrl().isBlank()) {
            throw new SQLException("JDBC URL must not be blank");
        }
        if (ds.getDriverClassName() == null || ds.getDriverClassName().isBlank()) {
            throw new SQLException("Driver class name must not be blank");
        }
    }

    private String rootCauseMessage(Throwable throwable) {
        Throwable rootCause = throwable;
        while (rootCause.getCause() != null) {
            rootCause = rootCause.getCause();
        }
        return rootCause.getMessage() == null ? rootCause.getClass().getSimpleName() : rootCause.getMessage();
    }

    /**
     * 关闭已缓存的外部驱动类加载器，释放JAR文件句柄。
     */
    @Override
    @PreDestroy
    public void close() {
        loadedDrivers.forEach((path, classLoader) -> {
            try {
                classLoader.close();
            } catch (Exception e) {
                log.warn("Failed to close JDBC driver classloader: path={}", path, e);
            }
        });
        loadedDrivers.clear();
    }
}
