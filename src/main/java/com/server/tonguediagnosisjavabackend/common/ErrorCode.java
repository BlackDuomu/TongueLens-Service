package com.server.tonguediagnosisjavabackend.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误代码枚举
 * 错误码分类：1000参数/2000认证/3000业务/5000系统
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    // 成功响应
    SUCCESS(200, "操作成功"),

    // 4xx HTTP状态码相关
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "访问被拒绝"),
    NOT_FOUND(404, "资源不存在"),

    // 5xx HTTP状态码相关
    SYSTEM_ERROR(500, "系统内部错误"),
    BUSINESS_ERROR(500, "业务处理错误"),
    REMOTE_SERVICE_ERROR(503, "远程服务错误"),

    // 1000+ 用户相关错误
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_INVALID_AUTH(1002, "用户认证信息无效"),
    USER_ALREADY_EXISTS(1003, "用户已存在"),
    LOGIN_FAILED(1004, "登录失败"),

    // 2000+ 文件相关错误
    FILE_UPLOAD_ERROR(2001, "文件上传失败"),
    FILE_TYPE_ERROR(2002, "文件类型不支持"),
    FILE_SIZE_ERROR(2003, "文件大小超出限制"),
    FILE_NOT_FOUND(2004, "文件不存在"),
    FILE_DELETE_ERROR(2005, "文件删除失败"),

    // 3000+ 业务相关错误
    TONGUE_IMAGE_NOT_FOUND(3001, "舌象图片不存在"),
    TONGUE_IMAGE_ACCESS_DENIED(3002, "无权访问该图片"),
    REPORT_NOT_FOUND(3101, "报告不存在"),
    PERMISSION_DENIED(3102, "权限不足"),

    // 4000+ AI服务相关错误
    AI_SERVICE_TIMEOUT(4001, "AI服务超时"),
    AI_ANALYSIS_FAILED(4002, "AI分析失败");

    private final int code;
    private final String message;
}
