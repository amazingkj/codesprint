package kr.co.direa.oauthserver.exception.code;

public enum RefreshingTokenErrorCode {
    INTERNAL_SERVER_ERROR_50001 ("50001", "시스템장애"),

    INVALID_PARAMETER_UNSUPPORTED_GRANTTYPE ("unsupported_grant_type", "올바르지 않은 권한부여 방식 입니다."),
    INVALID_PARAMETER_AUTHORIZATION ("invalid_Authorization", "잘못된 [Authorization] 입니다"),

    INVALID_PARAMETER_BLANK ("invalid_parameter", "Parameter cannot be blank"),

    INVALID_CLAIMS_SUBJECT ("invalid_claims_subject", "토큰 주제영역 정보가 없거나 잘못된 주제영역 정보입니다."),
    INVALID_CLAIMS_JTI ("invalid_claims_jti", "토큰 ID 정보가 없습니다."),
    INVALID_CLAIMS_IAT ("invalid_claims_iat", "토큰 발급일시 정보가 없습니다."),
    INVALID_CLAIMS_EXP ("invalid_claims_exp", "토큰 만료일시 정보가 없습니다."),
    INVALID_CLAIMS_RULE_ID ("invalid_claims_token_rule", "등록된 토큰 Rule Id 정보가 없습니다."),

    INVALID_TOKEN_UNREGISTERED ("unregistered_token", "토큰 발급내역이 없습니다."),
    INVALID_TOKEN_DISPOSED_REFRESH ("disposed_token", "갱신토큰은 폐기되었습니다."),
    INVALID_TOKEN_VALIDITY ("invalid_validity", "토큰 유효기간이 지정되지 않았습니다.");

    private final String errCode;
    private final String errMsg;

    public String getErrCode() {
        return this.errCode;
    }

    public String getErrMsg(){
        return this.errMsg;
    }

    RefreshingTokenErrorCode(final String ERR_CODE, final String ERR_MSG) {
        this.errCode = ERR_CODE;
        this.errMsg = ERR_MSG;
    }
}
