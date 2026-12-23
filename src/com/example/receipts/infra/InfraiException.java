package com.example.receipts.infra;

public final class InfraiException extends RuntimeException {
    private final String code;
    private final int statusCode;

    public InfraiException(String code, String hint, int statusCode) {
        super((code == null ? "INFRAI_ERROR" : code) + (hint == null ? "" : ": " + hint));
        this.code = code;
        this.statusCode = statusCode;
    }

    public String code() {
        return code;
    }

    public int statusCode() {
        return statusCode;
    }
}
