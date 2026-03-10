package com.mitorsh.errorfreetext.error;

public class BadRequestException extends ApiException {
    public BadRequestException(String message) {
        super(message, 40001);
    }
}

