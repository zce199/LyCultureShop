package com.Hqm.common.result;

import com.Hqm.common.exception.StatusCode;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Result<T> {

    private int code;
    private String message;
    private T data;

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(StatusCode.SUCCESS.code(),
                StatusCode.SUCCESS.message(),
                data);
    }

    public static Result<String> success() {
        return new Result<>(StatusCode.SUCCESS.code(),
                StatusCode.SUCCESS.message(),
                StatusCode.SUCCESS.message());
    }

    public static <T> Result<T> fail(StatusCode statusCode) {
        return new Result<>(statusCode.code(),
                statusCode.message(),
                null);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }
}
