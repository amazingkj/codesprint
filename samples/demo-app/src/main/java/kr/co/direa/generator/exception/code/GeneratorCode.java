package kr.co.direa.generator.exception.code;

public enum GeneratorCode {


    INVALID_INPUT_VALUE(400, "Cruz-Engine-C001", " Invalid Input Value"),
    METHOD_NOT_ALLOWED(405, "Cruz-Engine-C002", " Invalid Input Value"),
    HANDLE_ACCESS_DENIED(403, "Cruz-Engine-C006", "Access is Denied"),

    // Biz
    TOKEN_NOT_FOUND(400, "78899", "TOKEN_NOT_FOUND"),
    STATUS(403, "C006", "Access is Denied"),

    // 200
    OK_20000 (200, "00000", "처리 성공"),

    OK_20001 (200, "201", "Module is already Down."),
    OK_20002 (200, "202", "Module Execute Fail(Stop).\nGenerator log file check please."),




    // 400
    BAD_REQUEST_40001 (400, "Cruz-Engine-40001", "요청 파라미터에 문제가 있는 경우"),
    BAD_REQUEST_40002 (400, "Cruz-Engine-40002", "헤더 값 미존재"),

    // 401
    UNAUTHORIZED_40101 (401, "Cruz-Engine-40101", "유효하지 않은 접근토큰"),
    UNAUTHORIZED_40102 (401, "Cruz-Engine-40102", "허용되지 않은 원격지 IP"),
    UNAUTHORIZED_40103 (401, "Cruz-Engine-40103", "접근토큰이 폐기된 상태"),
    UNAUTHORIZED_40104 (401, "Cruz-Engine-40104", "API 사용 권한 없음 (불충분한 scope 등)"),
    UNAUTHORIZED_40105 (401, "Cruz-Engine-40105", "API-Key 설정되지 않았습니다"),
    UNAUTHORIZED_40106 (401, "Cruz-Engine-40106", "API-Key 일치하지 않습니다"),

    // 403
    FORBIDDEN_40301 (403, "Cruz-Engine-40301", "올바르지 않은 API 호출"),
    FORBIDDEN_40302 (403, "Cruz-Engine-40302", "일시적으로 해당 클라이언트의 요청이 제한됨"),
    FORBIDDEN_40303 (403, "Cruz-Engine-40303", "기관코드 확인 불가"),
    FORBIDDEN_40304 (403, "Cruz-Engine-40304", "최대 보존기간을 초과한 데이터 요청"),
    FORBIDDEN_40305 (403, "Cruz-Engine-40305", "자산이 유효한 상태가 아님(카드분실, 해지 등 자산의 현 상태가 정상이 아닌 경우)"),

    // 404
    NOT_FOUND_40401 (404, "Cruz-Engine-40401", "요청한 엔드포인트는 존재하지 않음(일반적인 HTTP 404 에러)"),
    NOT_FOUND_40402 (404, "Cruz-Engine-40402", "요청한 정보(예:자산, 기관정보, 전송요구내역 등)에 대한 정보는 존재하지 않음"),
    NOT_FOUND_40403 (404, "Cruz-Engine-40403", "정보주체(고객) 미존재"),
    NOT_FOUND_40404 (404, "Cruz-Engine-40404", "해지된 자산 (전송요구 당시에는 ‘해지’상태가 아니었으나, 정보 요청 시 ‘해지’된 상태인 경우)"),

    // 429
    TOO_MANY_REQUEST_42901 (429, "Cruz-Engine-42901", "정보제공 요청한도 초과"),
    TOO_MANY_REQUEST_42902 (429, "Cruz-Engine-42902", "일시적으로 해당 클라이언트의 요청이 제한됨"),

    // 500
    INTERNAL_SERVER_ERROR_50001 (500, "Cruz-Engine-50001", "시스템장애"),
    INTERNAL_SERVER_ERROR_50002 (500, "Cruz-Engine-50002", "API 요청 처리 실패"),
    INTERNAL_SERVER_ERROR_50097 (500, "300", "Gateway Port not Exist."),
    INTERNAL_SERVER_ERROR_50098 (500, "998", "요청 데이터가 없습니다."),
    INTERNAL_SERVER_ERROR_50099 (500, "999", ""),


    INTERNAL_SERVER_ERROR_50003 (500, "Cruz-Engine-50003", "처리시간 초과 에러"),
    INTERNAL_SERVER_ERROR_50004 (500, "Cruz-Engine-50004", "알수 없는 에러(예비 배정)"),

    // 500
    FLOW_ID_ERROR(500, "Cruz-Engine-50051", "해당 인터페이스로 등록된 Flow ID 가 존재하지 않습니다."),
    FLOW_UNABLE_TO_EXECUTE_METHOD(500, "Cruz-Engine-50052","Workflow 실행 중 오류 : 해당 클래스의 메소드를 실행할 수 없습니다. 시스템로그를 확인하여 주십시오."),
    FLOW_PARAMETER_IS_NOT_VALID(500, "Cruz-Engine-50053", "Workflow 실행 중 오류 : 해당 클래스의 메소드의 파라미터가 올바르지않습니다. 시스템로그를 확인하여 주십시오."),
    FLOW_CLASS_NOT_LOADED(500, "Cruz-Engine-50054", "Workflow 실행 중 오류 : 등록된 클래스가 정상적으로 로드되지 않았습니다. 패키지와 클래스 이름을 확인하십시오."),
    FLOW_UNDEFINED_ERROR_OCCURRED(500, "Cruz-Engine-50054", "Workflow 실행 중 오류 : 해당 클래스에서 정의되지않은 Exception이 발생하였습니다. 시스템로그를 확인하여 주십시오."),
    FLOW_ERROR_CREATING_INSTANCE(500, "Cruz-Engine-50055", "Workflow 실행 중 오류 : 클래스의 Instance 생성 중 오류입니다. 클래스의 타입/생성자/파라미터를 확인하여 주십시오."),
    FLOW_CLASS_RETURNED_NULL(500, "Cruz-Engine-50056", "Workflow 실행 중 오류 : 실행 클래스에서 해더객체(FlowHeader) 가 아닌 Null을 리턴하였습니다. 클래스를 확인하여주십시오."),

    CACHE_ERROR_DELETING(500, "Cruz-Engine-50070","Cache All Del 오류 : Cache 정보 전체 삭제중 오류입니다."),
    CACHE_UNABLE_TO_SAVE_DATA(500, "Cruz-Engine-50071","Cache Put 오류 : 해당 Cache에 데이터를 저장할 수 없습니다."),
    CACHE_KEY_DOES_NOT_EXIST(500, "Cruz-Engine-50072","key가 해당 캐쉬에 존재하지 않습니다."),
    CACHE_COULD_NOT_GET_CACHE(500, "Cruz-Engine-50073", "Cache 조회 오류 : 해당 Cache를 가져올 수 없습니다. Cache 및 CacheManager 정보를 확인해 주십시오."),
    CACHE_UNREGISTERED_API(500, "Cruz-Engine-50074", "Router Info 오류 : 미등록 API 입니다. API 등록 확인 바랍니다."),
    CACHE_URI_MISMATCH(500, "Cruz-Engine-50075", "Router Info 오류 : URI가 불일치 합니다."),
    CACHE_URI_IS_NULL(500, "Cruz-Engine-50076", "Router Info 오류 : URI 값이 없습니다."),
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

    public String getRsp_msg(){
        return this.rsp_msg;
    }


    GeneratorCode(int statusCode, final String rsp_code, final String rsp_msg) {
        this.statusCode = statusCode;
        this.rsp_code = rsp_code;
        this.rsp_msg = rsp_msg;
    }

}
