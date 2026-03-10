package com.mitorsh.errorfreetext.error;

import java.time.Instant;

public record ApiErrorResponse(
        String errorMessage,
        int errorCode,
        Instant timestamp,
        String path
) {
}

