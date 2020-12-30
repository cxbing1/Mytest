package com.maoyan.movie.taskcenter.domain.support.exceptions;

/**
 * 发送任务通知的异常
 * @author yangying14
 */
public class SendNoticeException extends RuntimeException {
    public SendNoticeException() {
    }

    public SendNoticeException(String message) {
        super(message);
    }

    public SendNoticeException(String message, Throwable cause) {
        super(message, cause);
    }

    public SendNoticeException(Throwable cause) {
        super(cause);
    }

    public SendNoticeException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
