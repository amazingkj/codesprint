package kr.co.direa.engine.exception.code;

/**
 * 엔진 코드 열거형
 * 엔진에서 발생하는 다양한 오류 상황에 대한 코드를 정의합니다.
 * HTTP 상태 코드, 응답 코드, 응답 메시지를 포함하여 클라이언트에게 일관된 오류 응답을 제공합니다.
 */
public enum EngineCode {

    /**
     * 공통 오류 코드
     * 시스템 전반에서 발생할 수 있는 일반적인 오류에 대한 코드입니다.
     */
    INTER_SERVER_ERROR(500, "COMMON-ERR-500", "INTER SERVER ERROR"),

    /**
     * 입력값 검증 오류 코드
     * 클라이언트 요청의 입력값 검증 과정에서 발생하는 오류에 대한 코드입니다.
     */
    INVALID_INPUT_VALUE(400, "Cruz-Engine-C001", " Invalid Input Value"),
    METHOD_NOT_ALLOWED(405, "Cruz-Engine-C002", " Invalid Input Value"),
    HANDLE_ACCESS_DENIED(403, "Cruz-Engine-C006", "Access is Denied"),
    INVALID_INPUT_EUREKA_CLIENT_VALUE(403, "Cruz-Engine-C007", "유레카 인스턴스 아이디를 찾을 수 없습니다."),

    /**
     * 비즈니스 로직 오류 코드
     * 비즈니스 로직 처리 중 발생하는 오류에 대한 코드입니다.
     */
    TOKEN_NOT_FOUND(400, "78899", "TOKEN_NOT_FOUND"),
    STATUS(403, "C006", "Access is Denied"),

    /**
     * 성공 응답 코드 (200)
     * 요청이 성공적으로 처리되었음을 나타내는 코드입니다.
     */
    OK_00000(200, "00000", "처리 성공"),

    /**
     * 잘못된 요청 오류 코드 (400)
     * 클라이언트의 요청이 잘못되었을 때 발생하는 오류에 대한 코드입니다.
     */
    BAD_REQUEST_40001(400, "Cruz-Engine-40001", "요청 파라미터에 문제가 있는 경우"),
    BAD_REQUEST_40002(400, "Cruz-Engine-40002", "헤더 값 미존재"),
    BAD_REQUEST_40003(400, "Cruz-Engine-40003", "잘못된 클래스 파라미터 값입니다. TransformFilter error"),
    BAD_REQUEST_40004(400, "Cruz-Engine-40004", "API MAPPING 값이 정의되지 않았습니다. TransformFilter error"),

    /**
     * 인증 오류 코드 (401)
     * 클라이언트의 인증이 실패했을 때 발생하는 오류에 대한 코드입니다.
     */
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

    /**
     * 접근 금지 오류 코드 (403)
     * 클라이언트가 접근 권한이 없는 리소스에 접근했을 때 발생하는 오류에 대한 코드입니다.
     */
    FORBIDDEN_40301(403, "Cruz-Engine-40301", "올바르지 않은 API 호출"),
    FORBIDDEN_40302(403, "Cruz-Engine-40302", "일시적으로 해당 클라이언트의 요청이 제한됨"),
    FORBIDDEN_40303(403, "Cruz-Engine-40303", "기관코드 확인 불가"),
    FORBIDDEN_40304(403, "Cruz-Engine-40304", "최대 보존기간을 초과한 데이터 요청"),
    FORBIDDEN_40305(403, "Cruz-Engine-40305", "자산이 유효한 상태가 아님(카드분실, 해지 등 자산의 현 상태가 정상이 아닌 경우)"),

    /**
     * 리소스 없음 오류 코드 (404)
     * 요청한 리소스를 찾을 수 없을 때 발생하는 오류에 대한 코드입니다.
     */
    NOT_FOUND_40401(404, "Cruz-Engine-40401", "요청한 엔드포인트는 존재하지 않음(일반적인 HTTP 404 에러)"),
    NOT_FOUND_40402(404, "Cruz-Engine-40402", "요청한 정보(예:자산, 기관정보, 전송요구내역 등)에 대한 정보는 존재하지 않음"),
    NOT_FOUND_40403(404, "Cruz-Engine-40403", "정보주체(고객) 미존재"),
    NOT_FOUND_40404(404, "Cruz-Engine-40404", "해지된 자산 (전송요구 당시에는 ‘해지’상태가 아니었으나, 정보 요청 시 ‘해지’된 상태인 경우)"),

    /**
     * 허용되지 않음 오류 코드 (406)
     * 클라이언트가 요청한 리소스의 특성과 맞지 않는 표현을 요청했을 때 발생하는 오류에 대한 코드입니다.
     */
    LIMITED_TRANSACTION(406, "Cruz-Engine-40600", "It's a limited transaction."),

    /**
     * 충돌 오류 코드 (409)
     * 요청이 현재 서버의 상태와 충돌할 때 발생하는 오류에 대한 코드입니다.
     */
    CONFLICT_WRONG_PARAM(409, "Cruz-Engine-40900", "종료시간이 시작시간보다 빠릅니다"),

    /**
     * 지원되지 않는 미디어 타입 오류 코드 (415)
     * 요청한 미디어 타입이 서버에서 지원되지 않을 때 발생하는 오류에 대한 코드입니다.
     */
    UNSUPPORTED_ENCODING_TYPE(415, "Cruz-Engine-40150", "UnsupportedEncodingException"),

    /**
     * 요청 횟수 초과 오류 코드 (429)
     * 클라이언트가 주어진 시간 동안 너무 많은 요청을 보냈을 때 발생하는 오류에 대한 코드입니다.
     */
    TOO_MANY_REQUEST_42901(429, "Cruz-Engine-42901", "정보제공 요청한도 초과"),
    TOO_MANY_REQUEST_42902(429, "Cruz-Engine-42902", "일시적으로 해당 클라이언트의 요청이 제한됨"),

    // QUOTA
    QUOTA_EXCEEDED(429, "Cruz-Api-42910", "API 사용량이 초과되었습니다."),
    QUOTA_DAILY_EXCEEDED(429, "Cruz-Api-42911", "일별 API 사용량을 초과했습니다."),
    QUOTA_MONTHLY_EXCEEDED(429, "Cruz-Api-42912", "월별 API 사용량을 초과했습니다."),
    QUOTA_GROUP_EXCEEDED(429, "Cruz-Api-42913", "그룹 단위 API 사용량을 초과했습니다."),
    QUOTA_INDIVIDUAL_EXCEEDED(429, "Cruz-Api-42914", "개별 API 사용량을 초과했습니다."),
    QUOTA_GROUP_NOT_FOUND(404, "Cruz-Api-40415", "Quota 그룹이 존재하지 않습니다."),
    QUOTA_POLICY_NOT_FOUND(404, "Cruz-Api-40416", "Quota 정책이 존재하지 않습니다."),

    /**
     * 서버 내부 오류 코드 (500)
     * 서버 내부에서 발생한 오류에 대한 코드입니다.
     */
    INTERNAL_SERVER_ERROR_50001(500, "Cruz-Engine-50001", "시스템장애"),
    INTERNAL_SERVER_ERROR_50002(500, "Cruz-Engine-50002", "API 요청 처리 실패"),
    INTERNAL_SERVER_ERROR_50003(500, "Cruz-Engine-50003", "처리시간 초과 에러"),
    INTERNAL_SERVER_ERROR_50004(500, "Cruz-Engine-50004", "알수 없는 에러(예비 배정)"),

    /**
     * 워크플로우 관련 오류 코드 (500)
     * 워크플로우 처리 과정에서 발생하는 오류에 대한 코드입니다.
     */
    FLOW_ID_ERROR(500, "Cruz-Engine-50051", "해당 인터페이스로 등록된 Flow ID 가 존재하지 않습니다."),
    FLOW_UNABLE_TO_EXECUTE_METHOD(500, "Cruz-Engine-50052", "Workflow 실행 중 오류 : 해당 클래스의 메소드를 실행할 수 없습니다. 시스템로그를 확인하여 주십시오."),
    FLOW_PARAMETER_IS_NOT_VALID(500, "Cruz-Engine-50053", "Workflow 실행 중 오류 : 해당 클래스의 메소드의 파라미터가 올바르지않습니다. 시스템로그를 확인하여 주십시오."),
    FLOW_CLASS_NOT_LOADED(500, "Cruz-Engine-50054", "Workflow 실행 중 오류 : 등록된 클래스가 정상적으로 로드되지 않았습니다. 패키지와 클래스 이름을 확인하십시오."),
    FLOW_UNDEFINED_ERROR_OCCURRED(500, "Cruz-Engine-50054", "Workflow 실행 중 오류 : 해당 클래스에서 정의되지않은 Exception이 발생하였습니다. 시스템로그를 확인하여 주십시오."),
    FLOW_ERROR_CREATING_INSTANCE(500, "Cruz-Engine-50055", "Workflow 실행 중 오류 : 클래스의 Instance 생성 중 오류입니다. 클래스의 타입/생성자/파라미터를 확인하여 주십시오."),
    FLOW_CLASS_RETURNED_NULL(500, "Cruz-Engine-50056", "Workflow 실행 중 오류 : 실행 클래스에서 해더객체(FlowHeader) 가 아닌 Null을 리턴하였습니다. 클래스를 확인하여주십시오."),
    FLOW_HEADER_ERROR(500, "Cruz-Engine-50057", "Workflow 실행 중 오류 : 헤더정보 가져오기 오류."),
    FLOW_DB_INSERT_ERROR(500, "Cruz-Engine-50058", "Workflow 실행 중 오류 : DB INSERT 오류."),
    FLOW_FILE_LOGGING_ERROR(500, "Cruz-Engine-50059", "Workflow 실행 중 오류 : FILE 로깅 중 기타오류."),

    /**
     * 캐시 관련 오류 코드 (500)
     * 캐시 처리 과정에서 발생하는 오류에 대한 코드입니다.
     */
    CACHE_ERROR_DELETING(500, "Cruz-Engine-50070", "Cache All Del 오류 : Cache 정보 전체 삭제중 오류입니다."),
    CACHE_UNABLE_TO_SAVE_DATA(500, "Cruz-Engine-50071", "Cache Put 오류 : 해당 Cache에 데이터를 저장할 수 없습니다."),
    CACHE_KEY_DOES_NOT_EXIST(500, "Cruz-Engine-50072", "key가 해당 캐쉬에 존재하지 않습니다."),
    CACHE_COULD_NOT_GET_CACHE(500, "Cruz-Engine-50073", "Cache 조회 오류 : 해당 Cache를 가져올 수 없습니다. Cache 및 CacheManager 정보를 확인해 주십시오."),
    CACHE_UNREGISTERED_API(500, "Cruz-Engine-50074", "Router Info 오류 : 미등록 API 입니다. API 등록 확인 바랍니다."),
    CACHE_URI_MISMATCH(500, "Cruz-Engine-50075", "Router Info 오류 : URI가 불일치 합니다."),
    CACHE_URI_IS_NULL(500, "Cruz-Engine-50076", "Router Info 오류 : URI 값이 없습니다."),

    /**
     * 라우터 규칙 관련 오류 코드 (500)
     * 라우터 규칙 처리 과정에서 발생하는 오류에 대한 코드입니다.
     */
    CACHE_WRONG_RULE_ID(500, "Cruz-Engine-50077", "Router Info 오류 : 전문ID를 정상적으로 생성하지 못했습니다. (해당 채널의 ID생성 규칙이 올바르게 등록되었는지 운영담당자에 문의)"),
    CACHE_RULE_ID_ERROR(500, "Cruz-Engine-50078", "Router Info 오류 : 전문ID생성 오류 (전문종별 및 업무구분코드 중 필드타입과 상이하게 데이터가 들어왔는지 여부 확인 (예) NUMBER TYPE인데 문자가 들어 온 경우"),
    CACHE_UNREGISTERED_RULE_ID(500, "Cruz-Engine-50079", "Router Info 오류 : 미등록전문입니다. 전문등록 확인 바랍니다."),

    ;

    /**
     * HTTP 상태 코드
     * 응답에 사용될 HTTP 상태 코드입니다.
     */
    private int statusCode;

    /**
     * 응답 코드
     * 오류를 식별하는 고유한 응답 코드입니다.
     */
    private final String rsp_code;

    /**
     * 응답 메시지
     * 오류에 대한 설명 메시지입니다.
     */
    private final String rsp_msg;

    /**
     * HTTP 상태 코드를 반환합니다.
     * 
     * @return HTTP 상태 코드
     */
    public int getStatusCode() {
        return this.statusCode;
    }

    /**
     * 응답 코드를 반환합니다.
     * 
     * @return 응답 코드
     */
    public String getRsp_code() {
        return this.rsp_code;
    }

    /**
     * 응답 메시지를 반환합니다.
     * 
     * @return 응답 메시지
     */
    public String getRsp_msg() {
        return this.rsp_msg;
    }

    /**
     * EngineCode 생성자
     * 
     * @param statusCode HTTP 상태 코드
     * @param rsp_code 응답 코드
     * @param rsp_msg 응답 메시지
     */
    EngineCode(int statusCode, final String rsp_code, final String rsp_msg) {
        this.statusCode = statusCode;
        this.rsp_code = rsp_code;
        this.rsp_msg = rsp_msg;
    }

}
