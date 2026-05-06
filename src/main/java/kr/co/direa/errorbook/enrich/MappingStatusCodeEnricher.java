package kr.co.direa.errorbook.enrich;

import kr.co.direa.errorbook.autoconfigure.ErrorBookProperties;
import kr.co.direa.errorbook.model.ErrorCodeEntry;
import org.springframework.core.Ordered;

import java.util.Map;

/**
 * application.yml의 error-book.status-code-mapping 으로
 * enum 자체에 statusCode 필드가 없는 코드(OAuth 등)에 statusCode를 채워준다.
 *
 * 매칭 우선순위:
 *   1. 코드값 단위 매핑 (예: "invalid_token" → 401)
 *   2. enum FQCN 클래스 단위 매핑 (예: "kr.co.direa....TokenErrorCode" → 500)
 *
 * HttpStatusEnricher(order=100)보다 먼저 실행되어 그쪽이 cause/severity까지 자동으로 채우게 한다.
 * 이미 statusCode가 채워져 있으면 건드리지 않는다.
 */
public class MappingStatusCodeEnricher implements ErrorEnricher, Ordered {

    private final ErrorBookProperties properties;

    public MappingStatusCodeEnricher(ErrorBookProperties properties) {
        this.properties = properties;
    }

    @Override
    public void enrich(ErrorCodeEntry entry) {
        if (entry.getStatusCode() != null) return;

        Map<String, Integer> mapping = properties.getStatusCodeMapping();
        if (mapping == null || mapping.isEmpty()) return;

        // 1. 코드값 단위 우선 (FQCN 클래스 default 보다 강함)
        if (entry.getCode() != null) {
            Integer byCode = mapping.get(entry.getCode());
            if (byCode != null) {
                entry.setStatusCode(byCode);
                return;
            }
        }

        // 코드 문자열에서 HTTP 상태가 추론 가능하면 클래스 default 적용을 건너뛴다.
        // (예: "50001" 은 HttpStatusEnricher 에서 500 으로 추론되므로 클래스 default 401 로 덮지 않는다)
        if (entry.getCode() != null && HttpStatusEnricher.inferFromCode(entry.getCode()) != null) return;

        // 2. FQCN 단위 fallback
        if (entry.getSourceClass() != null) {
            Integer byClass = mapping.get(entry.getSourceClass());
            if (byClass != null) {
                entry.setStatusCode(byClass);
            }
        }
    }

    @Override
    public int getOrder() {
        return 50;
    }
}
