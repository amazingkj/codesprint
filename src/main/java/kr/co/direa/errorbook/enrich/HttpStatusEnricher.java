package kr.co.direa.errorbook.enrich;

import kr.co.direa.errorbook.model.ErrorCodeEntry;
import org.springframework.core.Ordered;

import java.util.Map;

/**
 * HTTP 상태코드 기반으로 cause/solution/severity/httpStatusName을 보강한다.
 * statusCode가 비어있으면 코드 문자열에서 숫자 패턴을 추출해 추론한다.
 * (예: "Cruz-Engine-40101" → 401, "50001" → 500)
 */
public class HttpStatusEnricher implements ErrorEnricher, Ordered {

    private static final Map<Integer, String> NAMES = Map.ofEntries(
        Map.entry(200, "OK"),
        Map.entry(400, "Bad Request"),
        Map.entry(401, "Unauthorized"),
        Map.entry(403, "Forbidden"),
        Map.entry(404, "Not Found"),
        Map.entry(405, "Method Not Allowed"),
        Map.entry(406, "Not Acceptable"),
        Map.entry(409, "Conflict"),
        Map.entry(415, "Unsupported Media Type"),
        Map.entry(429, "Too Many Requests"),
        Map.entry(500, "Internal Server Error"),
        Map.entry(502, "Bad Gateway"),
        Map.entry(503, "Service Unavailable"),
        Map.entry(504, "Gateway Timeout")
    );

    private static final Map<Integer, String> CAUSES = Map.ofEntries(
        Map.entry(400, "클라이언트가 보낸 요청의 형식이나 값이 잘못된 경우 발생합니다."),
        Map.entry(401, "인증 실패 — 유효한 토큰이나 자격증명이 없거나 만료되었습니다."),
        Map.entry(403, "권한 부족 — 인증은 되었으나 해당 리소스 접근이 허용되지 않습니다."),
        Map.entry(404, "요청한 리소스가 존재하지 않거나 경로가 잘못되었습니다."),
        Map.entry(405, "허용되지 않은 HTTP 메소드로 요청한 경우입니다."),
        Map.entry(406, "서버가 클라이언트의 Accept 조건을 만족시킬 수 없습니다."),
        Map.entry(409, "리소스 상태와 충돌하는 요청 (중복 등록, 동시성 충돌 등)입니다."),
        Map.entry(415, "지원하지 않는 Content-Type 또는 인코딩으로 요청한 경우입니다."),
        Map.entry(429, "요청 한도(Rate Limit / Quota)를 초과했습니다."),
        Map.entry(500, "서버 내부 오류 — 처리 중 예외가 발생했습니다."),
        Map.entry(502, "업스트림 서버 응답 이상 — 게이트웨이/프록시가 잘못된 응답을 받았습니다."),
        Map.entry(503, "서비스 일시 불가 — 서버가 과부하 또는 점검 중입니다."),
        Map.entry(504, "업스트림 응답 지연 — 게이트웨이 타임아웃입니다.")
    );

    private static final Map<Integer, String> SOLUTIONS = Map.ofEntries(
        Map.entry(400, "요청 파라미터/페이로드 스펙을 확인하고 필수 값과 형식을 맞추세요."),
        Map.entry(401, "토큰 만료 여부 확인 후 재로그인 또는 토큰 재발급 절차를 진행하세요."),
        Map.entry(403, "API 사용 권한(scope, 자격) 등록 상태와 정책을 확인하세요."),
        Map.entry(404, "엔드포인트 경로, 리소스 식별자, 등록 여부를 확인하세요."),
        Map.entry(405, "API 명세에서 허용된 HTTP 메소드를 확인하세요."),
        Map.entry(406, "Accept 헤더 또는 응답 협상 조건을 확인하세요."),
        Map.entry(409, "동시성 충돌 또는 중복 데이터 여부를 확인하고 재시도하세요."),
        Map.entry(415, "Content-Type 헤더와 인코딩을 명세에 맞게 설정하세요."),
        Map.entry(429, "사용량 정책(Quota, Rate Limit)을 확인하고 호출 빈도를 조절하세요."),
        Map.entry(500, "서버 시스템 로그를 확인해 근본 원인을 파악하세요."),
        Map.entry(502, "업스트림 서비스 상태와 네트워크 연결을 확인하세요."),
        Map.entry(503, "서비스 상태/점검 일정을 확인 후 재시도하세요."),
        Map.entry(504, "업스트림 응답 시간 및 타임아웃 설정을 확인하세요.")
    );

    @Override
    public void enrich(ErrorCodeEntry entry) {
        Integer status = entry.getStatusCode();
        if (status == null && entry.getCode() != null) {
            status = inferFromCode(entry.getCode());
            if (status != null) entry.setStatusCode(status);
        }
        if (status == null) return;

        if (entry.getHttpStatusName() == null) {
            String name = NAMES.get(status);
            if (name != null) entry.setHttpStatusName(name);
        }
        if (entry.getCause() == null) {
            String cause = CAUSES.get(status);
            if (cause != null) entry.setCause(cause);
        }
        if (entry.getSolution() == null) {
            String sol = SOLUTIONS.get(status);
            if (sol != null) entry.setSolution(sol);
        }
        if (entry.getSeverity() == null) {
            entry.setSeverity(status >= 500 ? "ERROR" : status >= 400 ? "WARN" : "INFO");
        }
    }

    /**
     * 코드 문자열에서 HTTP 상태코드 추출.
     * "Cruz-Engine-40101" → 401, "50001" → 500, "503" → 503
     */
    static Integer inferFromCode(String code) {
        StringBuilder digits = new StringBuilder();
        for (char ch : code.toCharArray()) {
            if (Character.isDigit(ch)) digits.append(ch);
        }
        if (digits.length() < 3) return null;
        try {
            int candidate = Integer.parseInt(digits.substring(0, 3));
            if (candidate >= 100 && candidate < 600) return candidate;
        } catch (NumberFormatException ignored) {
        }
        return null;
    }

    @Override
    public int getOrder() {
        return 100;
    }
}
