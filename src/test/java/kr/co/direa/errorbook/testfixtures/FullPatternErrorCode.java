package kr.co.direa.errorbook.testfixtures;

/** statusCode + code + message 3필드 패턴 (CruzAPIM EngineCode 형) */
public enum FullPatternErrorCode {
    UNAUTHORIZED(401, "TEST-40101", "유효하지 않은 토큰"),
    SERVER_ERROR(500, "TEST-50001", "내부 오류");

    private final int statusCode;
    private final String rsp_code;
    private final String rsp_msg;

    FullPatternErrorCode(int statusCode, String rsp_code, String rsp_msg) {
        this.statusCode = statusCode;
        this.rsp_code = rsp_code;
        this.rsp_msg = rsp_msg;
    }

    public int getStatusCode() { return statusCode; }
    public String getRsp_code() { return rsp_code; }
    public String getRsp_msg() { return rsp_msg; }
}
