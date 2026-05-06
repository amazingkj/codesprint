package kr.co.direa.oauthserver.exception.code;

public enum AuthorizationErrorCode {

    INTERNAL_SERVER_ERROR_50001 ("50001", "시스템장애"),

    INVALID_PARAMETER_BLANK ("invalid_parameter", "Parameter cannot be blank"),
    INVALID_PARAMETER_UNSUPPORTEDTYPE ("unsupported_response_type", "지원하지 않는 반환유형입니다."),
    INVALID_PARAMETER_REDIRECTURI ("invalid_redirection", "등록된 클라이언트 Callback URL 과 일치하지 않습니다."),
    INVALID_PARAMETER_URINOTFOUND ("invalid_redirection", "잘못된 Redirect URI 입니다."),
    INVALID_PARAMETER_UNREGISTERED_CLIENT ("invalid_clientId", "등록되지 않은 클라이언트 입니다."),
    INVALID_PARAMETER_UNREGISTERED_AUTHCODE ("invalid_authorizationCode", "등록되지 않은 인가코드 입니다."),
    INVALID_PARAMETER_CODE_VERIFIER ("invalid_code_verifier", "등록되지 않은 검증코드 입니다.");

    private final String errCode;
    private final String errMsg;

    public String getErrCode() {
        return this.errCode;
    }

    public String getErrMsg(){
        return this.errMsg;
    }

    AuthorizationErrorCode(final String ERR_CODE, final String ERR_MSG) {
        this.errCode = ERR_CODE;
        this.errMsg = ERR_MSG;
    }
}
