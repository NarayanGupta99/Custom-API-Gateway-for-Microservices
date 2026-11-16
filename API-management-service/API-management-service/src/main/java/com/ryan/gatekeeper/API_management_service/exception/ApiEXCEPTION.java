package com.ryan.gatekeeper.API_management_service.exception;

import org.springframework.http.HttpStatus;

import java.net.HttpURLConnection;

public class ApiEXCEPTION extends RuntimeException {

    private final HttpStatus status;

    public ApiEXCEPTION(HttpStatus status , String message) {
        super(message);
        this.status=status;
    }

    public HttpStatus getStatus() {
        return status;
    }

}

