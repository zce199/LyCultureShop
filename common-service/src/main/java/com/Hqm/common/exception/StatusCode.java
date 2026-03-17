package com.Hqm.common.exception;

public enum StatusCode {

    SUCCESS(200, "成功"),

    // 通用错误
    SYSTEM_ERROR(500, "系统异常"),
    PARAM_ERROR(400, "参数错误"),
    NOT_FOUND(404, "资源不存在"),

    // 鉴权相关
    UNAUTHORIZED(401, "未登录"),
    FORBIDDEN(403, "无权限"),



    //验证码相关
    VERIFICATION_CODE_INVALID(1005, "验证码无效或已过期"),
    VERIFICATION_CODE_WRONG(1006, "验证码错误"),
    EMAIL_SEND_FAILED(1007, "邮件发送失败"),
    VERIFICATION_CODE_EXPIRED(1008, "验证码已过期"),
    VERIFICATION_CODE_NOT_FOUND(1009, "验证码不存在"),
    SEND_TOO_FREQUENTLY(1010, "发送过于频繁，请稍后再试"),

    // 业务相关
    USER_NOT_EXIST(1001, "用户不存在"),
    PASSWORD_ERROR(1002, "密码错误"),
    EMAIL_ALREADY_EXISTS(1003, "邮箱已存在"),
    USERNAME_ALREADY_EXISTS(1004, "用户名已存在"),

    // 文件相关
    FILE_UPLOAD_FAILED(1101, "文件上传失败"),
    FILE_NOT_FOUND(1102, "文件不存在"),
    FILE_READ_FAILED(1103, "文件读取失败"),

    // 购物车相关
    CART_ITEM_EXISTS(1201, "该商品已在购物车");

    private final int code;
    private final String message;

    StatusCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int code() {
        return code;
    }

    public String message() {
        return message;
    }
}
