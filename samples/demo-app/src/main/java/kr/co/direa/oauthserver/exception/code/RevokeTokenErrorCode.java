package kr.co.direa.oauthserver.exception.code;

public enum RevokeTokenErrorCode {

    INTERNAL_SERVER_ERROR_50001 ("50001", "시스템장애"),

    INVALID_PARAMETER_BLANK ("invalid_parameter", "Parameter cannot be blank"),
    INVALID_PARAMETER_UNREGISTERED_CLIENT ("invalid_clientId", "등록되지 않은 클라이언트 입니다."),
    INVALID_PARAMETER_AUTHORIZATION ("invalid_authorization", "잘못된 [Authorization] 입니다"),

    INVALID_CLAIMS_NOT_ACCESS ("invalid_claims_no_access", "접근토큰이 아닙니다."),
    INVALID_CLAIMS_NOT_REFRESH ("invalid_claims_no_refresh", "갱신토큰이 아닙니다."),
    INVALID_CLAIMS_SUBJECT ("invalid_claims_subject", "토큰 주제영역 정보가 없거나 잘못된 주제영역 정보입니다."),
    INVALID_CLAIMS_JTI ("invalid_claims_jti", "토큰 ID 정보가 없습니다."),
    INVALID_CLAIMS_IAT ("invalid_claims_iat", "토큰 발급일시 정보가 없습니다."),
    INVALID_CLAIMS_EXP ("invalid_claims_exp", "토큰 만료일시 정보가 없습니다."),


    INVALID_TOKEN_UNREGISTERED ("invalid_token", "토큰 발급내역이 없습니다.");

    private final String errCode;
    private final String errMsg;


    public String getErrCode() {
        return this.errCode;
    }

    public String getErrMsg(){
        return this.errMsg;
    }

    RevokeTokenErrorCode(final String ERR_CODE, final String ERR_MSG) {
        this.errCode = ERR_CODE;
        this.errMsg = ERR_MSG;
    }
}
