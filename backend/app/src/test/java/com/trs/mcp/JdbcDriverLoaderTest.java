package com.trs.mcp;

import com.trs.entity.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * JDBC驱动动态加载器测试。
 *
 * @author czhcc
 * @since 2026-08-24
 */
class JdbcDriverLoaderTest {

    @TempDir
    private Path tempDir;

    /**
     * 验证应用类路径中的驱动可以使用显式URL和驱动类名建立连接。
     *
     * @throws Exception 连接失败时抛出
     */
    @Test
    void shouldConnectWithClasspathDriver() throws Exception {
        DataSource dataSource = DataSource.builder()
                .jdbcUrl("jdbc:h2:mem:classpath-driver;DB_CLOSE_DELAY=-1")
                .driverClassName("org.h2.Driver")
                .username("sa")
                .password("")
                .build();

        try (JdbcDriverLoader loader = new JdbcDriverLoader();
             Connection connection = loader.getConnection(dataSource)) {
            assertThat(connection).isNotNull();
            assertThat(connection.isClosed()).isFalse();
        }
    }

    /**
     * 验证测试连接时可以从driverPath指定的外部JAR加载驱动。
     *
     * @throws Exception 创建测试驱动或连接失败时抛出
     */
    @Test
    void shouldLoadDriverFromConfiguredJar() throws Exception {
        Path driverJar = createExternalDriverJar();
        DataSource dataSource = DataSource.builder()
                .jdbcUrl("jdbc:external-test:sample")
                .driverClassName("external.ExternalTestDriver")
                .driverPath(driverJar.toString())
                .username("tester")
                .password("secret")
                .build();

        try (JdbcDriverLoader loader = new JdbcDriverLoader();
             Connection connection = loader.getConnection(dataSource)) {
            assertThat(connection).isNotNull();
            assertThat(connection.isClosed()).isFalse();
        }
    }

    /**
     * 验证外部驱动JAR不存在时返回明确错误。
     */
    @Test
    void shouldRejectMissingDriverJar() {
        DataSource dataSource = DataSource.builder()
                .jdbcUrl("jdbc:external-test:sample")
                .driverClassName("external.ExternalTestDriver")
                .driverPath(tempDir.resolve("missing-driver.jar").toString())
                .username("tester")
                .password("secret")
                .build();

        try (JdbcDriverLoader loader = new JdbcDriverLoader()) {
            assertThatThrownBy(() -> loader.getConnection(dataSource))
                    .isInstanceOf(java.sql.SQLException.class)
                    .hasMessageContaining("Driver jar not found");
        }
    }

    private Path createExternalDriverJar() throws IOException {
        Path sourceDir = tempDir.resolve("source/external");
        Path classesDir = tempDir.resolve("classes");
        Files.createDirectories(sourceDir);
        Files.createDirectories(classesDir);
        Path sourceFile = sourceDir.resolve("ExternalTestDriver.java");
        Files.writeString(sourceFile, externalDriverSource(), StandardCharsets.UTF_8);

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        assertThat(compiler).as("JDK compiler must be available").isNotNull();
        int compileResult = compiler.run(null, null, null,
                "-proc:none",
                "-encoding", "UTF-8",
                "-d", classesDir.toString(),
                sourceFile.toString());
        assertThat(compileResult).isZero();

        Path classFile = classesDir.resolve("external/ExternalTestDriver.class");
        Path jarFile = tempDir.resolve("external-test-driver.jar");
        try (JarOutputStream jarOutput = new JarOutputStream(Files.newOutputStream(jarFile))) {
            jarOutput.putNextEntry(new JarEntry("external/ExternalTestDriver.class"));
            Files.copy(classFile, jarOutput);
            jarOutput.closeEntry();
        }
        return jarFile;
    }

    private String externalDriverSource() {
        return """
                package external;

                import java.lang.reflect.Proxy;
                import java.sql.Connection;
                import java.sql.Driver;
                import java.sql.DriverPropertyInfo;
                import java.sql.SQLException;
                import java.util.Properties;
                import java.util.logging.Logger;

                public final class ExternalTestDriver implements Driver {
                    private boolean closed;

                    @Override
                    public Connection connect(String url, Properties info) throws SQLException {
                        if (!acceptsURL(url)) {
                            return null;
                        }
                        return (Connection) Proxy.newProxyInstance(
                                getClass().getClassLoader(),
                                new Class<?>[]{Connection.class},
                                (proxy, method, args) -> {
                                    if (method.getName().equals("close")) {
                                        closed = true;
                                        return null;
                                    }
                                    if (method.getName().equals("isClosed")) {
                                        return closed;
                                    }
                                    Class<?> returnType = method.getReturnType();
                                    if (!returnType.isPrimitive()) {
                                        return null;
                                    }
                                    if (returnType == boolean.class) {
                                        return false;
                                    }
                                    if (returnType == byte.class) {
                                        return (byte) 0;
                                    }
                                    if (returnType == short.class) {
                                        return (short) 0;
                                    }
                                    if (returnType == int.class) {
                                        return 0;
                                    }
                                    if (returnType == long.class) {
                                        return 0L;
                                    }
                                    if (returnType == float.class) {
                                        return 0F;
                                    }
                                    if (returnType == double.class) {
                                        return 0D;
                                    }
                                    if (returnType == char.class) {
                                        return '\\0';
                                    }
                                    return null;
                                });
                    }

                    @Override
                    public boolean acceptsURL(String url) {
                        return url != null && url.startsWith("jdbc:external-test:");
                    }

                    @Override
                    public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) {
                        return new DriverPropertyInfo[0];
                    }

                    @Override
                    public int getMajorVersion() {
                        return 1;
                    }

                    @Override
                    public int getMinorVersion() {
                        return 0;
                    }

                    @Override
                    public boolean jdbcCompliant() {
                        return false;
                    }

                    @Override
                    public Logger getParentLogger() {
                        return Logger.getGlobal();
                    }
                }
                """;
    }
}
