package com.n11bootcamp.jwtrefreshtokenodev.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class UserAlreadyExistsException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private final String field; // "username" veya "email"
    private final String value;

    public UserAlreadyExistsException(String field, String value) {
        super(String.format("Bu %s (%s) zaten kullanımda!", field, value));
        this.field = field;
        this.value = value;
    }

    public String getField() {
        return field;
    }

    public String getValue() {
        return value;
    }
}
