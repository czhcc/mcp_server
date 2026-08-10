package com.trs.exception;

import com.trs.constant.ResultCode;
import lombok.Getter;

/**
 * 业务异常
 *
 * @author czh
 * @since 2026-08-10
 */
@Getter
public class BusinessException extends RuntimeException {

    private final ResultCode resultCode;
    private final Object data;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.resultCode = resultCode;
        this.data = null;
    }

    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.resultCode = resultCode;
        this.data = null;
    }

    public BusinessException(ResultCode resultCode, Object data) {
        super(resultCode.getMessage());
        this.resultCode = resultCode;
        this.data = data;
    }
}
