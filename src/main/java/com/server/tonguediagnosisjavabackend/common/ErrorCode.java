package com.server.tonguediagnosisjavabackend.common;

public enum ErrorCode {
    // 成功
    SUCCESS(0, "操作成功"),

    // 1000 - 参数错误
    PARAM_ERROR(1000, "参数错误"),
    PARAM_INVALID(1001, "参数格式不正确"),
    PARAM_MISSING(1002, "必需参数缺失"),
    FILE_SIZE_EXCEEDED(1003, "文件大小超过限制"),
    FILE_TYPE_NOT_SUPPORTED(1004, "文件类型不支持"),

    // 2000 - 认证错误
    AUTH_ERROR(2000, "认证失败"),
    TOKEN_INVALID(2001, "Token无效"),
    TOKEN_EXPIRED(2002, "Token已过期"),
    LOGIN_FAILED(2003, "用户名或密码错误"),
    USER_NOT_FOUND(2004, "用户不存在"),
    PERMISSION_DENIED(2005, "权限不足"),

    // 3000 - 业务错误
    BUSINESS_ERROR(3000, "业务处理错误"),
    USER_ALREADY_EXISTS(3001, "用户名已存在"),
    TONGUE_IMAGE_NOT_FOUND(3002, "舌象图片不存在"),
    REPORT_NOT_FOUND(3003, "报告不存在"),
    AI_ANALYSIS_FAILED(3004, "AI分析失败"),
    UPLOAD_FAILED(3005, "文件上传失败"),

    // 5000 - 系统错误
    SYSTEM_ERROR(5000, "系统内部错误"),
    DATABASE_ERROR(5001, "数据库错误"),
    REMOTE_SERVICE_ERROR(5002, "远程服务调用失败"),
    STORAGE_ERROR(5003, "存储服务错误"),
    AI_SERVICE_TIMEOUT(5004, "AI服务超时"),
    CONFIG_ERROR(5005, "配置错误");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
