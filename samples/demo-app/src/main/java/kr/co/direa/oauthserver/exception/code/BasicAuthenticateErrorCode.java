package kr.co.direa.oauthserver.exception.code;


public enum BasicAuthenticateErrorCode {
    INTERNAL_SERVER_ERROR_50001 ("50001", "시스템장애"),

    INVALID_AUTHORIZATION ("invalid_authorization", "잘못된 Authorization 입니다."),
    INVALID_AUTHORIZATION_NULL ("null_authorization", "Authorization is null."),
    INVALID_AUTHORIZATION_TYPE ("Unsupported_authorization_type", "지원하지 않는 인증 타입입니다.");

    private final String errCode;
    private final String errMsg;


    public String getErrCode() {
        return this.errCode;
    }

    public String getErrMsg(){
        return this.errMsg;
    }

    BasicAuthenticateErrorCode(final String ERR_CODE, final String ERR_MSG) {
        this.errCode = ERR_CODE;
        this.errMsg = ERR_MSG;
    }


}
