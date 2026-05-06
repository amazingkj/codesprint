package kr.co.direa.errorbook.enrich;

import kr.co.direa.errorbook.model.ErrorCodeEntry;

/**
 * 수집된 ErrorCodeEntry에 부가 정보를 채워주는 보강기.
 * AutoConfiguration에 빈으로 등록되며, Ordered 순서대로 적용된다.
 */
public interface ErrorEnricher {
    void enrich(ErrorCodeEntry entry);
}
