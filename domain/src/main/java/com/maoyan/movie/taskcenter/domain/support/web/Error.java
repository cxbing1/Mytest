package com.maoyan.movie.taskcenter.domain.support.web;

import java.beans.ConstructorProperties;

/**
 * @Author wuwenliang
 * @Date 2019/7/17 下午8:10
 * @Email wuwenliang02@maoyan.com
 */
public class Error {

    private int code;
    private String message;

    public static Error.ErrorBuilder builder() {
        return new Error.ErrorBuilder();
    }

    public int getCode() {
        return this.code;
    }

    public String getMessage() {
        return this.message;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public boolean equals(Object o) {
        if(o == this) {
            return true;
        } else if(!(o instanceof Error)) {
            return false;
        } else {
            Error other = (Error)o;
            if(!other.canEqual(this)) {
                return false;
            } else if(this.getCode() != other.getCode()) {
                return false;
            } else {
                String this$message = this.getMessage();
                String other$message = other.getMessage();
                if(this$message == null) {
                    if(other$message != null) {
                        return false;
                    }
                } else if(!this$message.equals(other$message)) {
                    return false;
                }

                return true;
            }
        }
    }

    protected boolean canEqual(Object other) {
        return other instanceof Error;
    }

    @Override
    public int hashCode() {
        boolean PRIME = true;
        byte result = 1;
        int result1 = result * 59 + this.getCode();
        String $message = this.getMessage();
        result1 = result1 * 59 + ($message == null?0:$message.hashCode());
        return result1;
    }

    @Override
    public String toString() {
        return "Error(code=" + this.getCode() + ", message=" + this.getMessage() + ")";
    }

    @ConstructorProperties({"code", "message"})
    public Error(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public Error() {
    }

    public static class ErrorBuilder {
        private int code;
        private String message;

        ErrorBuilder() {
        }

        public Error.ErrorBuilder code(int code) {
            this.code = code;
            return this;
        }

        public Error.ErrorBuilder message(String message) {
            this.message = message;
            return this;
        }

        public Error build() {
            return new Error(this.code, this.message);
        }

        @Override
        public String toString() {
            return "Error.ErrorBuilder(code=" + this.code + ", message=" + this.message + ")";
        }
    }
}
