package com.maoyan.movie.taskcenter.domain.support.exceptions;

/**
 * 调用rpc的异常
 * @author yangying14
 */
public class RpcInvokeException extends RuntimeException {
    public RpcInvokeException() {
    }

    public RpcInvokeException(String message) {
        super(message);
    }

    public RpcInvokeException(String message, Throwable cause) {
        super(message, cause);
    }

    public RpcInvokeException(Throwable cause) {
        super(cause);
    }

    public RpcInvokeException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
