package com.ryan.gatekeeper.gateway.exception;

import org.springframework.http.HttpStatus;

public class GatewayPolicyException extends RuntimeException {

    private HttpStatus httpStatus;
    private  String outcome;

    public GatewayPolicyException(HttpStatus httpStatus, String  message, String outcome) {

        super(message);
        this.httpStatus = httpStatus;
        this.outcome = outcome;
    }


}
