package com.mitorsh.errorfreetext.error;

import lombok.Getter;

@Getter
public class ApiException extends RuntimeException {
    private final int errorCode;

    public ApiException(String message, int errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

}

