package com.mitorsh.errorfreetext.error;

public class NotFoundException extends BaseException {
    public NotFoundException(String message) {
        super(message, 40401);
    }
}

