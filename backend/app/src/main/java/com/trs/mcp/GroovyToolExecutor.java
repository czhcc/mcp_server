package com.trs.mcp;

import com.trs.entity.ToolParam;
import com.trs.entity.ToolVersion;
import groovy.lang.Binding;
import groovy.lang.GroovyShell;
import lombok.extern.slf4j.Slf4j;
import org.codehaus.groovy.control.CompilerConfiguration;
import org.codehaus.groovy.control.customizers.ImportCustomizer;
import org.codehaus.groovy.control.customizers.SecureASTCustomizer;
import org.codehaus.groovy.runtime.MethodClosure;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Groovy 脚本执行引擎
 * <p>
 * 负责执行工具配置的 Groovy 脚本，提供：
 * <ul>
 *   <li>参数注入：$paramName 获取工具参数值</li>
 *   <li>上下文注入：_mate 获取 MCP 调用上下文（来自 _meta）</li>
 *   <li>沙箱限制：禁止危险操作（System.exit、文件操作、网络等）</li>
 *   <li>结果标准化：将脚本返回值转换为统一的 ScriptResult</li>
 * </ul>
 *
 * @author czh
 * @since 2026-08-11
 */
@Component
@Slf4j
public class GroovyToolExecutor {

    private final CompilerConfiguration compilerConfig;

    public GroovyToolExecutor() {
        this.compilerConfig = createSecureConfig();
    }

    /**
     * 执行 Groovy 脚本
     *
     * @param version   工具版本（包含脚本内容）
     * @param params    参数定义列表
     * @param arguments MCP 调用传入的参数值
     * @param mate      MCP 调用上下文（来自 _meta）
     * @return 标准化的脚本执行结果
     */
    public ScriptResult execute(ToolVersion version, List<ToolParam> params,
                                Map<String, Object> arguments, Map<String, Object> mate) {
        return executeWithStdout(version, params, arguments, mate, false);
    }

    /**
     * 执行 Groovy 脚本并捕获 stdout 输出（用于测试场景）
     *
     * @param version   工具版本（包含脚本内容）
     * @param params    参数定义列表
     * @param arguments MCP 调用传入的参数值
     * @param mate      MCP 调用上下文（来自 _meta）
     * @return 标准化的脚本执行结果（含 stdout）
     */
    public ScriptResult executeForTest(ToolVersion version, List<ToolParam> params,
                                       Map<String, Object> arguments, Map<String, Object> mate) {
        return executeWithStdout(version, params, arguments, mate, true);
    }

    private ScriptResult executeWithStdout(ToolVersion version, List<ToolParam> params,
                                           Map<String, Object> arguments, Map<String, Object> mate,
                                           boolean captureStdout) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream stdoutBuffer = null;
        PrintStream capturingStream = null;

        if (captureStdout) {
            stdoutBuffer = new ByteArrayOutputStream();
            capturingStream = new PrintStream(stdoutBuffer, true, StandardCharsets.UTF_8);
            System.setOut(capturingStream);
        }

        try {
            Binding binding = createBinding(params, arguments, mate);
            GroovyShell shell = new GroovyShell(binding, compilerConfig);
            Object rawResult = shell.evaluate(version.getScriptContent());
            ScriptResult result = normalizeResult(rawResult);

            if (captureStdout && stdoutBuffer != null) {
                capturingStream.flush();
                String stdout = stdoutBuffer.toString(StandardCharsets.UTF_8);
                result.setStdout(stdout);
            }

            return result;
        } catch (SecurityException e) {
            log.warn("Script security violation: {}", e.getMessage());
            return ScriptResult.fail("脚本安全限制: " + e.getMessage());
        } catch (Exception e) {
            log.error("Script execution error: {}", e.getMessage(), e);
            return ScriptResult.fail("脚本执行异常: " + e.getMessage());
        } finally {
            System.setOut(originalOut);
        }
    }

    private Binding createBinding(List<ToolParam> params, Map<String, Object> arguments,
                                  Map<String, Object> mate) {
        Binding binding = new Binding();

        for (ToolParam param : params) {
            String name = param.getName();
            Object value = arguments.get(name);
            binding.setVariable(name, convertValue(value, param.getDataType()));
        }

        binding.setVariable("_mate", mate != null ? mate : Map.of());

        binding.setVariable("Result", Map.of(
                "OK", ScriptResult.CODE_OK,
                "FAIL", ScriptResult.CODE_FAIL
        ));

        ScriptRestHelper restHelper = new ScriptRestHelper();
        if (mate != null) {
            Object token = mate.get("auth_token");
            if (token != null) {
                restHelper.setAuthToken(token.toString());
            }
        }
        binding.setVariable("rest", new MethodClosure(restHelper, "call"));

        return binding;
    }

    private Object convertValue(Object value, String dataType) {
        if (value == null) return null;
        return switch (dataType) {
            case "number" -> {
                if (value instanceof Number n) yield n;
                try {
                    yield Double.parseDouble(value.toString());
                } catch (NumberFormatException e) {
                    yield value;
                }
            }
            case "boolean" -> {
                if (value instanceof Boolean b) yield b;
                yield Boolean.parseBoolean(value.toString());
            }
            case "object", "array" -> value;
            default -> value.toString();
        };
    }

    /**
     * 标准化脚本返回值
     */
    @SuppressWarnings("unchecked")
    private ScriptResult normalizeResult(Object rawResult) {
        if (rawResult == null) {
            return ScriptResult.ok(null);
        }

        if (rawResult instanceof List<?> list) {
            if (list.isEmpty()) {
                return ScriptResult.ok(null);
            }

            String code = list.size() > 0 ? String.valueOf(list.get(0)) : ScriptResult.CODE_OK;
            String message = list.size() > 1 ? String.valueOf(list.get(1)) : "";
            Object data = list.size() > 2 ? list.get(2) : null;
            List<String> warnings = list.size() > 3 && list.get(3) instanceof List<?> w
                    ? w.stream().map(String::valueOf).toList()
                    : List.of();

            return ScriptResult.builder()
                    .code(code)
                    .message(message)
                    .data(data)
                    .warnings(warnings)
                    .build();
        }

        if (rawResult instanceof Map<?, ?> map) {
            String code = map.containsKey("code") ? String.valueOf(map.get("code")) : ScriptResult.CODE_OK;
            String message = map.containsKey("message") ? String.valueOf(map.get("message")) : "";
            Object data = map.get("data");
            List<String> warnings = map.get("warnings") instanceof List<?> w
                    ? w.stream().map(String::valueOf).toList()
                    : List.of();

            return ScriptResult.builder()
                    .code(code)
                    .message(message)
                    .data(data)
                    .warnings(warnings)
                    .build();
        }

        return ScriptResult.ok(rawResult);
    }

    /**
     * 创建安全的编译器配置
     * <p>
     * 限制：
     * <ul>
     *   <li>禁止 System.exit, Runtime.exec, ProcessBuilder</li>
     *   <li>禁止文件 I/O (File, FileInputStream, FileOutputStream)</li>
     *   <li>禁止网络操作 (Socket, URL, HttpURLConnection)</li>
     *   <li>禁止反射 (Class.forName, Method.invoke)</li>
     *   <li>允许常用工具类 (JSON, Collections, Math, String)</li>
     * </ul>
     */
    private CompilerConfiguration createSecureConfig() {
        CompilerConfiguration config = new CompilerConfiguration();

        SecureASTCustomizer secure = new SecureASTCustomizer();

        secure.setDisallowedImports(List.of(
                "java.io.**",
                "java.nio.**",
                "java.net.**",
                "java.lang.reflect.**",
                "java.lang.ProcessBuilder",
                "java.lang.Runtime",
                "groovy.lang.GroovyShell",
                "groovy.lang.GroovyClassLoader"
        ));

        secure.setDisallowedStaticImports(List.of(
                "java.lang.System",
                "java.lang.Runtime"
        ));

        secure.setDisallowedReceiversClasses(List.of(
                System.class,
                Runtime.class,
                ProcessBuilder.class,
                Class.class
        ));

        ImportCustomizer imports = new ImportCustomizer();
        imports.addImport("JsonOutput", "groovy.json.JsonOutput");
        imports.addImport("JsonSlurper", "groovy.json.JsonSlurper");
        imports.addStarImports("java.util");

        config.addCompilationCustomizers(secure, imports);
        return config;
    }
}
