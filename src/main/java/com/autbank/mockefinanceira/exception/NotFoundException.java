package com.autbank.mockefinanceira.exception;


public class NotFoundException extends Exception {
    private int code;
    public NotFoundException(int code, String msg) {
        super(msg);
        this.code = code;
    }
}
