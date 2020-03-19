package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;

@ThriftStruct
public class Error {

    private long code;
    private String message;
    private String traceInfo;

    public Error() {
    }

    public Error(ErrorCodeEnum errorCodeEnum, String traceInfo) {
        this.code = errorCodeEnum.getCode();
        this.message = errorCodeEnum.getDesc();
        this.traceInfo = traceInfo;
    }

    public Error(long code, String message, String traceInfo) {
        this.code = code;
        this.message = message;
        this.traceInfo = traceInfo;
    }

    @ThriftField(1)
    public long getCode() {
        return this.code;
    }

    @ThriftField
    public void setCode(long code) {
        this.code = code;
    }

    @ThriftField(2)
    public String getMessage() {
        return this.message;
    }

    @ThriftField
    public void setMessage(String message) {
        this.message = message;
    }

    @ThriftField(3)
    public String getTraceInfo() {
        return this.traceInfo;
    }

    @ThriftField
    public void setTraceInfo(String traceInfo) {
        this.traceInfo = traceInfo;
    }

    @Override
    public String toString() {
        return "Error{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", traceInfo='" + traceInfo + '\'' +
                '}';
    }
}
