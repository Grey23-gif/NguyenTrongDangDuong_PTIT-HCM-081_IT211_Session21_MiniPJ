package com.rikkei.minipj.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenActionException extends AppException {
    public ForbiddenActionException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
