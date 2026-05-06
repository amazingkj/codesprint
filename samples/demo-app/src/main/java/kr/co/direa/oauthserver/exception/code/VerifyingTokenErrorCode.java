package kr.co.direa.oauthserver.exception.code;

public enum VerifyingTokenErrorCode {
    INTERNAL_SERVER_ERROR_50001 ("50001", "시스템장애"),

    INVALID_GRANT_ALGORITHM("invalid_algorithm", "서명 알고리즘이 일치하지 않습니다."),
    INVALID_GRANT_SIGNATURE_VERIFICATION("invalid_signature_verification", "서명 검증 오류입니다."),
    INVALID_GRANT_TOKEN_EXPIRED("invalid_expired_token", "갱신토큰이 만료되었습니다."),
    INVALID_GRANT_INVALID_CLAIM("invalid_claim", "올바른 Claim 이 아닙니다."),
    INVALID_GRANT_JWT_VERIFICATION("invalid_jwt_verification", "토큰 검증 오류입니다.");


    private final String errCode;
    private final String errMsg;

    public String getErrCode() {
        return this.errCode;
    }

    public String getErrMsg(){
        return this.errMsg;
    }

    VerifyingTokenErrorCode(final String ERR_CODE, final String ERR_MSG) {
        this.errCode = ERR_CODE;
        this.errMsg = ERR_MSG;
    }
}
