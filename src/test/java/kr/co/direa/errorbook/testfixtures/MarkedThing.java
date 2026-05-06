package kr.co.direa.errorbook.testfixtures;

import kr.co.direa.errorbook.annotation.ErrorCode;

/**
 * 클래스명에 Code/Error/Exception 도 없고 패키지에 .exception. 도 없지만,
 * @ErrorCode 마킹으로 인식되는 케이스.
 */
@ErrorCode(category = "결제", severity = "CRITICAL")
public enum MarkedThing {
    PAYMENT_FAIL("PAY-9001", "결제 실패");

    private final String code;
    private final String message;

    MarkedThing(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() { return code; }
    public String getMessage() { return message; }
}
