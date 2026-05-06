package kr.co.direa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ErrorBook 데모 애플리케이션.
 * 기동 후 http://localhost:8080/error-book/ 접속.
 *
 * 의존성 한 줄(error-book-spring-boot-starter)만으로
 * 같은 모듈에 들어있는 모든 에러코드 enum이 자동 수집된다.
 */
@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
