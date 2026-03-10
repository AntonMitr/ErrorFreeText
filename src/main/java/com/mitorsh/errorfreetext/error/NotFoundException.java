package com.mitorsh.errorfreetext.error;

public class NotFoundException extends ApiException {
    public NotFoundException(String message) {
        super(message, 40401);
    }
}

