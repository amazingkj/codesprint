package kr.co.direa.oauthserver.exception.code;


public enum AccessTokenErrorCode {
    INTERNAL_SERVER_ERROR_50001 ("50001", "시스템장애"),

    INVALID_PARAMETER_UNSUPPORTED_GRANTTYPE ("unsupported_grant_type", "올바르지 않은 권한부여 방식 입니다."),
    INVALID_PARAMETER_UNREGISTERED_AUTHCODE ("invalid_authorizationCode", "등록되지 않은 인가코드 입니다."),
    INVALID_PARAMETER_UNREGISTERED_CODE_VERIFIER ("invalid_code_verifier", "이미 토큰발급에 사용된 검증코드 입니다."),
    INVALID_PARAMETER_USED_AUTHCODE ("invalid_authorizationCode", "이미 토큰발급에 사용된 인가코드 입니다."),
    INVALID_PARAMETER_WRONG_USERNAME ("invalid_username", "잘못된 username 입니다."),
    INVALID_PARAMETER_WRONG_PASSWORD ("invalid_password", "잘못된 password 입니다."),
    INVALID_PARAMETER_TOKENVALIDITY ("invalid_tokenValidity", "토큰유효기간이 지정되지 않았습니다."),
    INVALID_PARAMETER_REFRESHTOKENVALIDITY ("invalid_tokenValidity", "갱신토큰유효기간이 지정되지 않았습니다."),

    INVALID_PARAMETER_REDIRECTURI ("invalid_redirection", "등록된 클라이언트 Callback URL과 일치하지 않습니다."),
    INVALID_PARAMETER_URINOTFOUND ("invalid_redirection", "Redirect Uri - Not Found"),
    INVALID_PARAMETER_UNREGISTERED_CLIENT ("invalid_clientId", "등록되지 않은 클라이언트 입니다."),
    INVALID_PARAMETER_AUTHORIZATION ("invalid_Authorization", "잘못된 [Authorization] 입니다"),

    INVALID_GRANTTYPE("invalid_grantType","허가된 권한부여 방식이 아닙니다.");

    private final String errCode;
    private final String errMsg;

    public String getErrCode() {
        return this.errCode;
    }

    public String getErrMsg(){
        return this.errMsg;
    }

    AccessTokenErrorCode(final String ERR_CODE, final String ERR_MSG) {
        this.errCode = ERR_CODE;
        this.errMsg = ERR_MSG;
    }
}
