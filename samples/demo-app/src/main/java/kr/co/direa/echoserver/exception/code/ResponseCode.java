package kr.co.direa.echoserver.exception.code;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ResponseCode {
    INTERNAL_ERROR(500,"ECHO-ERR-5000","INTERNAL_SERVER_ERROR")
    ;

    private int statusCode;
    private String errorCode;
    private String message;
}
