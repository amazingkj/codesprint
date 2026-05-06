package kr.co.direa.errorbook.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 에러코드 enum/필드를 명시적으로 마킹하기 위한 애노테이션.
 * 자동 휴리스틱으로 잡히지 않는 enum을 강제로 인식시키거나,
 * 카테고리/심각도 등 메타데이터를 오버라이드할 때 사용한다.
 * 마킹하지 않아도 자동 휴리스틱이 대부분 잡아내므로 선택적 사용이다.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD})
public @interface ErrorCode {
    /** 분류 카테고리 (미지정시 코드 prefix/패키지로 자동 추정) */
    String category() default "";

    /** 심각도 — INFO, WARN, ERROR, CRITICAL */
    String severity() default "";

    /** 발생 원인 설명 (미지정시 HTTP 상태코드 기반으로 자동 보강) */
    String cause() default "";

    /** 해결 가이드 (미지정시 코드 prefix 기반으로 자동 보강) */
    String solution() default "";
}
