package com.server.tonguediagnosisjavabackend.common;

public enum ErrorCode {
    SUCCESS(0),
    PARAM_ERROR(1000),
    AUTH_ERROR(2000),
    BUSINESS_ERROR(3000),
    SYSTEM_ERROR(5000);

    private final int code;
    ErrorCode(int c){ this.code = c; }
    public int getCode(){ return code; }
}
