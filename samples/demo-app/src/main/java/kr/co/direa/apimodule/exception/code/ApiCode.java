package kr.co.direa.apimodule.exception.code;

public enum ApiCode {

	//common
	INTER_SERVER_ERROR(500, "COMMON-ERR-500", "INTER SERVER ERROR"),
	INVALID_INPUT_VALUE(400, "Cruz-Api-C001", " Invalid Input Value"),
	METHOD_NOT_ALLOWED(405, "Cruz-Api-C002", " Invalid Input Value"),
	HANDLE_ACCESS_DENIED(403, "Cruz-Api-C006", "Access is Denied"),

	// 200
	OK_00000(200, "00000", "처리 성공"),

	// 400
	BAD_REQUEST_40010(400, "Cruz-Api-40010", "요청 파라미터에 문제가 있는 경우"),
	BAD_REQUEST_40020(400, "Cruz-Api-40020", "헤더 값 미존재"),

	/* FLOW */
	BAD_REQUEST_40030(400, "Cruz-Api-40030", "PreFlow에 지정한 Flow ID가 존재하지 않습니다. Flow를 먼저 등록하세요."),
	BAD_REQUEST_40031(400, "Cruz-Api-40031", "postFlow에 지정한 Flow ID가 존재하지 않습니다. Flow를 먼저 등록하세요."),

	/* API MAPPING ID */
	BAD_REQUEST_40040(400, "Cruz-Api-40040", "API_MAPPING ID가 유효하지 않습니다. 등록되어 있는 API_MAPPING ID를 먼저 확인하세요."),

	/* API ID */
	BAD_REQUEST_40051(400, "Cruz-Api-40051", "API ID가 존재하지 않습니다"),
	BAD_REQUEST_40052(400, "Cruz-Api-40052",
		"이미 존재하는 API ID 입니다"),

	BAD_REQUEST_40060(400, "Cruz-Api-40060", "다른 API에 등록되어있는 송신 주소입니다."),
	BAD_REQUEST_40061(400, "Cruz-Api-40061",
		"같은 수신 메서드와 수신 주소를 등록한 API가 이미 존재합니다."),

	/* FAllBACK ID */
	BAD_REQUEST_40070(400, "Cruz-Api-40070", "Fallback ID가 유효하지 않습니다. 등록되어 있는 Fallback ID를 먼저 확인하세요."),
	BAD_REQUEST_40071(400, "Cruz-Api-40071", "CircuitBreaker 정보가 등록되어 있지 않습니다. 비정상적인 경로로 등록한 API입니다."),
	BAD_REQUEST_40072(400, "Cruz-Api-40072", "동일한 CircuitBreaker 정보가 등록되어 있습니다."),

	/* Eureka */
	BAD_REQUEST_40080(400, "Cruz-Api-40080", "Eureka Instance를 사용하는 것으로 선택하였으나 EurekaInstanceName 값을 입력하지 않았습니다"),

	// 401
	UNAUTHORIZED_40101(401, "Cruz-Api-40101", "유효하지 않은 접근토큰"),

	// 404
	NOT_FOUND_40401(404, "Cruz-Api-40401", "요청한 엔드포인트는 존재하지 않음(일반적인 HTTP 404 에러)"),

	// 406
	LIMITED_TRANSACTION(406, "Cruz-Api-40600", "It's a limited transaction."),

	// 409
	CONFLICT_WRONG_PARAM(409, "Cruz-Api-40900", "종료시간이 시작시간보다 빠릅니다"),

	// 429
	TOO_MANY_REQUEST_42901(429, "Cruz-Api-42901", "정보제공 요청한도 초과"),
	TOO_MANY_REQUEST_42902(429, "Cruz-Api-42902", "일시적으로 해당 클라이언트의 요청이 제한됨"),

	// 500
	INTERNAL_SERVER_ERROR_50001(500, "Cruz-Api-50001", "시스템장애"),
	INTERNAL_SERVER_ERROR_50002(500, "Cruz-Api-50002", "API 요청 처리 실패"),
	INTERNAL_SERVER_ERROR_50003(500, "Cruz-Api-50003", "처리시간 초과 에러"),
	INTERNAL_SERVER_ERROR_50004(500, "Cruz-Api-50004", "알수 없는 에러(예비 배정)");
	private final int statusCode;
	private final String responseCode;
	private final String responseMessage;

	public int getStatusCode() {
		return this.statusCode;
	}

	public String getResponseCode() {
		return this.responseCode;
	}

	public String getResponseMessage() {
		return this.responseMessage;
	}

	ApiCode(int statusCode, final String responseCode, final String rsp_msg) {
		this.statusCode = statusCode;
		this.responseCode = responseCode;
		this.responseMessage = rsp_msg;
	}

}
