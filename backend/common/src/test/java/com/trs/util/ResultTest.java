package com.trs.util;

import com.trs.constant.ResultCode;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 返回结果包装类测试
 *
 * @author czh
 * @since 2026-08-10
 */
class ResultTest {

    @Test
    void shouldCreateSuccessResult() {
        Result<String> result = Result.success();

        assertThat(result.getCode()).isEqualTo(ResultCode.SUCCESS.getCode());
        assertThat(result.getMessage()).isEqualTo(ResultCode.SUCCESS.getMessage());
        assertThat(result.getTimestamp()).isNotNull();
    }

    @Test
    void shouldCreateSuccessResultWithData() {
        String data = "test data";
        Result<String> result = Result.success(data);

        assertThat(result.getCode()).isEqualTo(ResultCode.SUCCESS.getCode());
        assertThat(result.getData()).isEqualTo(data);
    }

    @Test
    void shouldCreateErrorResult() {
        Result<String> result = Result.error(ResultCode.BAD_REQUEST);

        assertThat(result.getCode()).isEqualTo(ResultCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo(ResultCode.BAD_REQUEST.getMessage());
    }

    @Test
    void shouldCreateErrorResultWithCustomMessage() {
        String customMessage = "custom error message";
        Result<String> result = Result.error(ResultCode.BAD_REQUEST, customMessage);

        assertThat(result.getCode()).isEqualTo(ResultCode.BAD_REQUEST.getCode());
        assertThat(result.getMessage()).isEqualTo(customMessage);
    }
}
