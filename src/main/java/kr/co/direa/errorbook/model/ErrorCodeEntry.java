package kr.co.direa.errorbook.model;

/**
 * 수집된 에러코드 한 건을 나타내는 모델.
 * 스캐너가 채운 raw 정보 + 보강기(Enricher)가 채운 cause/solution/category 등을 담는다.
 */
public class ErrorCodeEntry {

    /** 응답 코드 값 (예: Cruz-Engine-40101, invalid_token) */
    private String code;

    /** 응답 메시지 */
    private String message;

    /** HTTP 상태 코드 (없을 수 있음) */
    private Integer statusCode;

    /** 카테고리 — 자동 추정 또는 @ErrorCode로 지정 */
    private String category;

    /** 심각도 — INFO, WARN, ERROR, CRITICAL */
    private String severity;

    /** 발생 원인 설명 (HTTP 상태코드/코드 prefix 기반으로 자동 생성) */
    private String cause;

    /** 해결 가이드 (코드 prefix 기반으로 자동 생성) */
    private String solution;

    /** 수집된 enum 클래스의 FQCN */
    private String sourceClass;

    /** enum 상수명 */
    private String sourceMember;

    /** 수집된 enum 클래스의 short name (UI 표시용) */
    private String sourceClassShort;

    /** HTTP 상태 표준 명칭 (예: Unauthorized) */
    private String httpStatusName;

    /** 모듈명 — 코드 prefix에서 추출 (예: Engine, Api, Gateway) */
    private String module;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Integer getStatusCode() { return statusCode; }
    public void setStatusCode(Integer statusCode) { this.statusCode = statusCode; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getCause() { return cause; }
    public void setCause(String cause) { this.cause = cause; }
    public String getSolution() { return solution; }
    public void setSolution(String solution) { this.solution = solution; }
    public String getSourceClass() { return sourceClass; }
    public void setSourceClass(String sourceClass) { this.sourceClass = sourceClass; }
    public String getSourceMember() { return sourceMember; }
    public void setSourceMember(String sourceMember) { this.sourceMember = sourceMember; }
    public String getSourceClassShort() { return sourceClassShort; }
    public void setSourceClassShort(String sourceClassShort) { this.sourceClassShort = sourceClassShort; }
    public String getHttpStatusName() { return httpStatusName; }
    public void setHttpStatusName(String httpStatusName) { this.httpStatusName = httpStatusName; }
    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }
}
