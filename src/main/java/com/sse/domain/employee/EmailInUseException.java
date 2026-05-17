package com.sse.domain.employee;

public class EmailInUseException extends Exception {

    public EmailInUseException(String email) {
        super("Email %s is already in use".formatted(email));
    }
}
