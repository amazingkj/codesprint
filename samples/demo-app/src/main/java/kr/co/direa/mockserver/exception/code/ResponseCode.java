package kr.co.direa.mockserver.exception.code;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ResponseCode {
	PARTIAL_CACHE_REFRESH(206, "MOCK-ERR-5010", "CACHE REFRESH가 부분적으로 실패했습니다."),

	NOT_NULL_VIOLATION(400, "VALID-ERR-1001", "null이 허용되지 않습니다."),

	LATENCY_MIN_GREATER_THAN_MAX(400, "VALID-ERR-1002", "응답지연 최소시간이 응답지연 최대시간보다 큽니다."),

	TEMPLATE_PREFIX_INVALID(400, "VALID-ERR-1003", "템플릿 값은 'faker.' 또는 'req.'로 시작해야 합니다."),

	UNREGISTERED_API(500, "MOCK-ERR-5001", "미등록 Mock API 입니다. API 등록 확인 바랍니다."),

	NO_MATCHING_RESPONSE(404, "MOCK-ERR-5002", "조건에 맞는 Response 값이 없습니다."),

	BAD_REQUEST_TARGET_TYPE(400, "MOCK-ERR-5003", "올바른 TARGET TYPE이 아닙니다."),

	BAD_REQUEST_MATCH_TYPE(400, "MOCK-ERR-5004", "올바른 MACH TYPE이 아닙니다."),

	BAD_REQUEST_JOIN_CONDITION(400, "MOCK-ERR-5005", "올바른 JOIN CONDITION이 아닙니다."),

	BAD_REQUEST_FAKER_TYPE(400, "MOCK-ERR-5006", "올바른 FAKER TYPE이 아닙니다."),

	BAD_REQUEST_REQ_TYPE(400, "MOCK-ERR-5007", "올바른 REQUEST TYPE이 아닙니다."),

	BAD_REQUEST_REQ_UNIQUEID(400, "MOCK-ERR-5008",
		"올바른 UNIQUE ID 형식이 아닙니다. String, 혹은 List String 인지 확인해주세요."),
	BAD_REQUEST_UNIQUEIDISNULL(400, "MOCK-ERR-5009",
		"CACHE REFRESH 할 UNIQUE ID가 BODY에 없습니다. "),
	BAD_REQUEST_CACHE_REFRESH(500, "MOCK-ERR-5011",
		"CACHE REFRESH 실패"),

	INTERNAL_ERROR(500, "MOCK-ERR-5000", "INTERNAL_SERVER_ERROR");

	private int statusCode;
	private String errorCode;
	private String message;
}
