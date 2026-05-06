package kr.co.direa.oauthserver.exception.code;

public enum TokenErrorCode {



    INTERNAL_SERVER_ERROR_50001 ("50001", "시스템장애"),

    INVALID_PARAMETER_UNREGISTERED_CLIENT ("invalid_clientId", "등록되지 않은 클라이언트 입니다."),

    INVALID_PARAMETER_UNREGISTERED_DEVICECODE ("invalid_deviceCode", "등록되지 않은 디바이스 입니다."),

    INVALID_TOKEN_UNREGISTERED ("invalid_token", "토큰 발급내역이 없습니다."),

    FAILURE_SAVE ("fail to register", "DB 등록에 실패했습니다.");

    private final String errCode;
    private final String errMsg;

    public String getErrCode() {
        return this.errCode;
    }

    public String getErrMsg(){
        return this.errMsg;
    }

    TokenErrorCode(final String ERR_CODE, final String ERR_MSG) {
        this.errCode = ERR_CODE;
        this.errMsg = ERR_MSG;
    }
}
