package com.questionbank.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    NOT_FOUND(404, "资源不存在"),
    DATA_EXIST(600, "数据已存在"),
    DATA_NOT_EXIST(601, "数据不存在"),
    DATA_RELATED(602, "存在关联数据，无法删除");

    private final Integer code;
    private final String message;
}
