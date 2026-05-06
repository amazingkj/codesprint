package kr.co.direa.errorbook.testfixtures;

/** statusCode 필드 없이 (code, message) 만 있는 패턴 (OAuth TokenErrorCode 형) */
public enum NoStatusErrorCode {
    INVALID_TOKEN("invalid_token", "토큰 발급내역이 없습니다."),
    INTERNAL_50001("50001", "시스템장애");

    private final String errCode;
    private final String errMsg;

    NoStatusErrorCode(String errCode, String errMsg) {
        this.errCode = errCode;
        this.errMsg = errMsg;
    }

    public String getErrCode() { return errCode; }
    public String getErrMsg() { return errMsg; }
}
