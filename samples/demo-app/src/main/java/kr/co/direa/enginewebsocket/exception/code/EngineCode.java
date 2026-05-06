package kr.co.direa.enginewebsocket.exception.code;

public enum EngineCode {

    // 400
    BAD_REQUEST_40002(400, "Cruz-Engine-40002", "헤더 값 미존재"),

    // 401
    UNAUTHORIZED_40101(401, "Cruz-Engine-40101", "유효하지 않은 접근토큰"),
    UNAUTHORIZED_40102(401, "Cruz-Engine-40102", "허용되지 않은 원격지 IP"),
    UNAUTHORIZED_40103(401, "Cruz-Engine-40103", "접근토큰이 폐기된 상태"),
    UNAUTHORIZED_40104(401, "Cruz-Engine-40104", "API 사용 권한 없음 (불충분한 scope 등)"),
    UNAUTHORIZED_40105(401, "Cruz-Engine-40105", "Auth-Key가 없습니다"),
    UNAUTHORIZED_40106(401, "Cruz-Engine-40106", "Auth-Key가 일치하지 않습니다"),
    UNAUTHORIZED_40107(401, "Cruz-Engine-40107", "Auth-Key가 설정되지 않았습니다"),
    UNAUTHORIZED_40108(401, "Cruz-Engine-40108", "Auth-Key가 만료되었습니다"),
    UNAUTHORIZED_40109(401, "Cruz-Engine-40109", "Auth-Key가 폐기되었습니다"),
    UNAUTHORIZED_40110(401, "Cruz-Engine-40110", "Auth-Key가 정지되었습니다"),
    TOKEN_NOT_FOUND(401, "Cruz-Engine-40108", "토큰이 존재하지 않습니다"),

    // 403
    FORBIDDEN_40301(403, "Cruz-Engine-40301", "올바르지 않은 API 호출"),
    FORBIDDEN_40302(403, "Cruz-Engine-40302", "일시적으로 해당 클라이언트의 요청이 제한됨"),

    // 404
    NOT_FOUND_40401(404, "Cruz-Engine-40401", "요청한 엔드포인트는 존재하지 않음(일반적인 HTTP 404 에러)"),

    // 429
    TOO_MANY_REQUEST_42901(429, "Cruz-Engine-42901", "정보제공 요청한도 초과"),

    INTERNAL_SERVER_ERROR_50001(500, "Cruz-Engine-50001", "시스템장애"),
    // 500
    FLOW_ID_ERROR(500, "Cruz-Engine-50051", "해당 인터페이스로 등록된 Flow ID 가 존재하지 않습니다."),
    FLOW_UNABLE_TO_EXECUTE_METHOD(500, "Cruz-Engine-50052", "Workflow 실행 중 오류 : 해당 클래스의 메소드를 실행할 수 없습니다. 시스템로그를 확인하여 주십시오."),
    FLOW_PARAMETER_IS_NOT_VALID(500, "Cruz-Engine-50053", "Workflow 실행 중 오류 : 해당 클래스의 메소드의 파라미터가 올바르지않습니다. 시스템로그를 확인하여 주십시오."),
    FLOW_CLASS_NOT_LOADED(500, "Cruz-Engine-50054", "Workflow 실행 중 오류 : 등록된 클래스가 정상적으로 로드되지 않았습니다. 패키지와 클래스 이름을 확인하십시오."),
    FLOW_UNDEFINED_ERROR_OCCURRED(500, "Cruz-Engine-50054", "Workflow 실행 중 오류 : 해당 클래스에서 정의되지않은 Exception이 발생하였습니다. 시스템로그를 확인하여 주십시오."),
    FLOW_ERROR_CREATING_INSTANCE(500, "Cruz-Engine-50055", "Workflow 실행 중 오류 : 클래스의 Instance 생성 중 오류입니다. 클래스의 타입/생성자/파라미터를 확인하여 주십시오."),
    FLOW_CLASS_RETURNED_NULL(500, "Cruz-Engine-50056", "Workflow 실행 중 오류 : 실행 클래스에서 해더객체(FlowHeader) 가 아닌 Null을 리턴하였습니다. 클래스를 확인하여주십시오."),
    CACHE_COULD_NOT_GET_CACHE(500, "Cruz-Engine-50073", "Cache 조회 오류 : 해당 Cache를 가져올 수 없습니다. Cache 및 CacheManager 정보를 확인해 주십시오."),
    CACHE_UNREGISTERED_API(500, "Cruz-Engine-50074", "Router Info 오류 : 미등록 API 입니다. API 등록 확인 바랍니다."),
    ;

    private int statusCode;
    private final String rsp_code;
    private final String rsp_msg;

    public int getStatusCode() {
        return this.statusCode;
    }

    public String getRsp_code() {
        return this.rsp_code;
    }

    public String getRsp_msg() {
        return this.rsp_msg;
    }


    EngineCode(int statusCode, final String rsp_code, final String rsp_msg) {
        this.statusCode = statusCode;
        this.rsp_code = rsp_code;
        this.rsp_msg = rsp_msg;
    }

}
