package com.maoyan.movie.taskcenter.domain.support.exceptions;

import com.maoyan.movie.taskcenter.domain.support.ClearPosition;

/**
 * 清理任务的超时
 */
public class ClearTimeoutException extends RuntimeException {

    public ClearTimeoutException() {
    }

    public ClearTimeoutException(ClearPosition cp, long deadline) {
        super("clear job timeout, position:" + cp + " deadline:" + deadline);
    }

    public ClearTimeoutException(String message) {
        super(message);
    }

    public ClearTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }

    public ClearTimeoutException(Throwable cause) {
        super(cause);
    }

    public ClearTimeoutException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
