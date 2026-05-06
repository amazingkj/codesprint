# ErrorBook

> Spring Boot 의존성 한 줄로, 코드 곳곳에 흩어진 에러코드 enum을 자동 수집해 검색 가능한 웹 UI와 Word/HTML 문서로 제공하는 라이브러리.

**컨셉**: Swagger UI for Error Codes — 코드 = 문서, 코드가 바뀌면 문서도 자동으로 따라간다.

---

## 해결하려는 문제

- 에러코드가 enum / static final / properties 등에 흩어져 있어 전체 목록 파악이 어렵다
- 수동으로 정리한 에러코드 문서가 코드 변경 후 동기화되지 않는다
- 신규 입사자 / 고객사 기술지원 시 "이 에러코드가 무엇을 의미하는가" 질문이 반복된다
- Swagger UI 같은 자동 생성 도구가 에러코드에는 없다

---

## 빠른 시작

`pom.xml`에 의존성 한 줄을 추가한다.

```xml
<dependency>
    <groupId>kr.co.direa</groupId>
    <artifactId>error-book-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

애플리케이션을 기동하면 콘솔에 다음 로그가 출력된다.

```
ErrorBook: 265개 에러코드 수집 완료 (스캔 패키지: [kr.co.direa])
```

브라우저에서 `http://<host>:<port>/error-book/` 으로 접속하면 수집된 에러코드 목록이 보인다.

---

## 동작 원리

1. Spring Boot가 기동되면서 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 를 통해 `ErrorBookAutoConfiguration` 이 자동 등록된다.
2. `ErrorBookRegistry` 가 `@PostConstruct` 시점에 클래스패스를 스캔한다.
3. 다음 휴리스틱 중 하나라도 만족하는 enum을 에러코드 enum으로 인식한다.
   - 클래스명에 `Code`, `Error`, `Exception` 포함
   - 패키지 경로에 `.exception.`, `.error.`, `.errorcode.` 포함
   - `@ErrorCode` 애노테이션 마킹
4. enum의 getter 이름 패턴으로 필드를 추출한다.
   - **코드**: `getCode`, `getResponseCode`, `getRsp_code`, `getErrCode`, ...
   - **메시지**: `getMessage`, `getResponseMessage`, `getRsp_msg`, `getErrMsg`, `getDescription`, ...
   - **HTTP 상태**: `getStatusCode`, `getStatus`, `getHttpStatus`, ...
5. 보강기(Enricher)가 빈 필드를 채운다.
   - `HttpStatusEnricher` — 코드 문자열에서 HTTP 상태코드를 추론하고(`Cruz-Engine-40101` → 401), 표준 명칭/카테고리/severity를 자동 매핑
   - `PrefixCategoryEnricher` — 코드 prefix(`Cruz-Engine-` → `Engine`)와 패키지 경로에서 모듈명 추출

> **AI는 사용하지 않는다.** 룰 기반으로 cause/category/severity를 채우므로 외부 API 의존이 없고 네트워크/응답 지연 영향이 없다.

---

## 인식하는 enum 패턴

CruzAPIM의 16개 enum, 265개 에러코드를 모두 무수정으로 인식한다 (검증 완료).

```java
// 패턴 1: (int statusCode, String code, String message)
public enum EngineCode {
    UNAUTHORIZED_40101(401, "Cruz-Engine-40101", "유효하지 않은 접근토큰"),
    ...

    private int statusCode;
    private final String rsp_code;
    private final String rsp_msg;
}

// 패턴 2: (String code, String message) — statusCode 미정의
// → 코드 문자열의 숫자 패턴(예: "50001")에서 자동 추론
public enum TokenErrorCode {
    INTERNAL_SERVER_ERROR_50001("50001", "시스템장애"),
    ...

    private final String errCode;
    private final String errMsg;
}

// 패턴 3: 명시적 마킹 (선택) — 휴리스틱이 잡지 못하거나 카테고리/심각도를 강제할 때
@ErrorCode(category = "결제", severity = "CRITICAL")
public enum PaymentErrorCode { ... }
```

---

## 설정 (`application.yml`)

```yaml
error-book:
  enabled: true                          # 기본 true
  scan-packages:                         # 비우면 @SpringBootApplication 패키지 자동 사용
    - kr.co.direa

  # Word 다운로드 시 표지 / 제·개정 이력에 사용되는 메타데이터
  document:
    title: "CruzAPIM 에러응답코드"
    subtitle: "자동 수집된 에러코드 사전"
    version: "1.5.0"
    date: "2026.05.06"
    organization: "DIREA"
    history:
      - version: "0.1"
        date: "2020.02.28"
        content: "최초 작성"
        author: "김지인"
      - version: "1.5.0"
        date: "2026.05.06"
        content: "ErrorBook 라이브러리로 자동 수집 전환"
        author: "김지인"
```

---

## 엔드포인트

| URL | 설명 |
|-----|------|
| `GET /error-book/` | 웹 UI — 검색 / 카테고리·모듈·HTTP 필터 / 모듈별 그루핑 / 다운로드 |
| `GET /error-book/api/codes` | 수집된 에러코드 JSON 전체 |
| `GET /error-book/api/summary` | 카테고리 / 모듈 / 출처 enum / HTTP 상태 통계 |
| `GET /error-book/api/export/html` | HTML 다운로드 (모듈별 섹션 번호 + 행 번호) |
| `GET /error-book/api/export/word` | Word(.doc) 다운로드 (표지 / 이력 / 목차 / 본문) |
| `GET /error-book/api/export/csv` | CSV 다운로드 (모든 필드 포함, UTF-8 BOM — Excel 호환) |

다운로드 엔드포인트는 `?module=<모듈명>` 쿼리로 특정 모듈만 추출 가능하다.

```
GET /error-book/api/export/word?module=oauthserver
→ filename="error-book-oauthserver.doc"
```

UI에서 모듈 필터를 선택하면 다운로드 버튼의 URL이 자동으로 갱신된다.

---

## 데모 앱 실행

```bash
# 1. 라이브러리 install
cd D:/codesprint
mvnw -DskipTests install

# 2. 데모 앱 빌드 + 기동
mvnw -f samples/demo-app/pom.xml -DskipTests clean package
java -jar samples/demo-app/target/error-book-demo-1.0.0-SNAPSHOT.jar

# 3. http://localhost:12085/error-book/ 접속
```

데모 앱은 CruzAPIM의 16개 에러코드 enum을 동일 패키지 구조로 가져와 265개 코드를 자동 수집한다.

---

## 적용 방식 3가지

| 방식 | 설명 | 적합한 상황 |
|------|------|-------------|
| **A. 모듈별 개별 적용** | 각 web 모듈 `pom.xml`에 의존성 한 줄 | 모듈마다 자기 에러코드만 별도 페이지로 보여주는 운영 |
| **B. 통합 뷰 모듈 신설** | `error-book-app` 같은 모듈 하나에 starter + 모든 *Code 모듈을 dep으로 묶음 | 운영자/QA가 한 화면에서 전체 에러코드 검색 — 본 데모와 동일 구조 |
| **C. 사내 Nexus에 배포** | starter jar를 사내 Maven repo에 배포 | 여러 프로젝트에서 의존성 한 줄로 재사용 |

CruzAPIM 본체 코드를 한 줄도 수정하지 않고도 동작한다 (휴리스틱이 기존 enum을 인식하므로).

---

## 디렉토리 구조

```
D:/codesprint/
├── pom.xml                                # error-book-spring-boot-starter
├── src/main/java/kr/co/direa/errorbook/
│   ├── annotation/ErrorCode.java          # 옵션 마킹 애노테이션
│   ├── scanner/EnumErrorCodeScanner.java  # 휴리스틱 스캐너 (핵심)
│   ├── enrich/                            # 보강기
│   │   ├── HttpStatusEnricher.java
│   │   └── PrefixCategoryEnricher.java
│   ├── export/                            # 문서 생성
│   │   ├── HtmlExporter.java
│   │   └── WordExporter.java              # Apache POI 없이 Office HTML 호환
│   ├── web/ErrorBookController.java
│   └── autoconfigure/                     # Spring Boot Auto-Config
├── src/main/resources/
│   ├── META-INF/spring/...AutoConfiguration.imports
│   └── META-INF/resources/error-book/     # 웹 UI 정적 리소스
│       ├── index.html
│       ├── app.js
│       └── style.css
├── samples/demo-app/                      # CruzAPIM enum 시뮬레이션 데모
└── output/                                # 미리 생성된 샘플 결과물
    ├── error-book-sample.doc              # 전체 모듈 통합
    ├── error-book-oauthserver.doc         # 모듈 필터 적용
    └── error-book-sample.html
```

---

## 향후 확장

- **springdoc-openapi 통합** — Spring Boot 컨트롤러의 API 명세를 OpenAPI JSON으로 추출해 "API 목록" 섹션을 자동 생성. (현재는 안내 섹션만 존재)
- **Spring REST Docs 통합** — 테스트 기반의 정확한 API 스펙을 결합
- **statusCode 외부 매핑** — enum 자체에 statusCode 필드가 없는 경우(OAuth 등) yaml로 클래스/코드값 단위 매핑 등록
- **PDF 다운로드** — iText / OpenPDF 기반
- **다국어 메시지** — 한/영/일 자동 번역
- **에러코드 변경 이력** — 빌드 간 추가/삭제/변경 추적

---

## 환경

- Spring Boot 3.5.6 / Java 21 / Maven
- 의존성: `spring-boot-starter-web` (Apache POI 등 외부 라이브러리 사용 안 함)

---

## 작성

- 김지인
- 최초 작성: 2026.05.06
