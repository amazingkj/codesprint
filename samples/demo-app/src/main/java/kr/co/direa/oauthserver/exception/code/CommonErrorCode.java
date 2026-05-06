package kr.co.direa.oauthserver.exception.code;

public enum CommonErrorCode {

    BAD_REQUEST_40001 ("400001", "BadRequest"),


    METHOD_NOT_ALLOWED_40501("405001", "METHOD_NOT_ALLOWED"),




    ;

    private final String errCode;
    private final String errMsg;

    public String getErrCode() {
        return this.errCode;
    }

    public String getErrMsg(){
        return this.errMsg;
    }

    CommonErrorCode(final String ERR_CODE, final String ERR_MSG) {
        this.errCode = ERR_CODE;
        this.errMsg = ERR_MSG;
    }
}
