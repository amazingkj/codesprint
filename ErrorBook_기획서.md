# ErrorBook — 에러코드 자동 수집 & 문서화 라이브러리

## 한 줄 요약

> Spring Boot 프로젝트에 의존성 한 줄 추가만으로, 흩어져 있는 에러코드를 자동 수집하고 검색 가능한 웹 UI와 Word/HTML 문서로 제공하는 라이브러리

---

## 1. 배경 및 문제 정의

### 현재 상황
- 솔루션(CruzAPIM) 내 에러코드가 **enum 18개에 265개 항목**이 모듈별로 흩어져 있음 (Engine, OAuth, Gateway, Mock, Generator 등)
- 신규 입사자, 고객사 기술지원 시 "이 에러코드가 뭐야?" 질문이 반복 발생
- 에러코드 문서를 수동으로 정리하는 작업이 주기적으로 발생하지만, 코드 변경에 따른 동기화가 안 됨
- Swagger UI처럼 코드에서 자동 생성되는 에러코드 문서 도구가 없음
- 특히 사이트 납품 시 "에러코드 문서 정리해달라"는 요청이 반복적으로 들어옴

### 핵심 Pain Point
| 문제 | 영향 |
|------|------|
| 에러코드가 코드 곳곳에 흩어져 있음 | 전체 목록 파악 불가 |
| 수동 문서화 → 코드와 불일치 | 잘못된 정보로 대응 지연 |
| enum마다 필드 이름이 다름 (`rsp_code`, `responseCode`, `errCode` 등) | 통합 문서화의 자동화가 어려움 |
| 고객사별 커스텀 에러코드 관리 어려움 | 기술지원 비용 증가 |

---

## 2. 제품 개요

### 컨셉
**"Swagger UI for Error Codes"**

Swagger가 API 명세를 코드에서 자동 생성하듯, ErrorBook은 에러코드 명세를 코드에서 자동 수집해 웹 UI와 문서로 제공한다.

### 동작 방식

```
[ 프로젝트에 Maven 의존성 한 줄 추가 ]
                ↓
[ Spring Boot Auto-Configuration 자동 등록 ]
                ↓
  ┌─────────────────────────────────────┐
  │  클래스패스 휴리스틱 enum 스캔      │
  │   - 클래스명: Code/Error/Exception  │
  │   - 패키지: .exception./.error./    │
  │   - @ErrorCode 마킹(선택)           │
  └─────────────────────────────────────┘
                ↓
  ┌─────────────────────────────────────┐
  │  getter 패턴으로 필드 추출          │
  │   - code: getCode/getRsp_code/...   │
  │   - message: getMessage/getRsp_msg/ │
  │   - statusCode: getStatusCode/...   │
  └─────────────────────────────────────┘
                ↓
  ┌─────────────────────────────────────┐
  │  Enricher 후처리 (룰 기반, AI 없음) │
  │   - 코드값 → HTTP 상태 추론         │
  │   - HTTP → cause/severity 매핑      │
  │   - 코드 prefix → 모듈명 추출       │
  │   - 패키지 → 모듈명 fallback        │
  └─────────────────────────────────────┘
                ↓
[ /error-book 웹 UI + REST API 제공 ]
                ↓
[ 검색 / 모듈·카테고리 필터 / 그루핑 / Word·HTML 다운로드 ]
```

---

## 3. 핵심 기능

### 3.1 자동 에러코드 스캔 (Core)

**자동 인식 휴리스틱 — `@ErrorCode` 마킹 없이도 동작**

```java
// 패턴 1: (statusCode, code, message)
public enum EngineCode {
    UNAUTHORIZED_40101(401, "Cruz-Engine-40101", "유효하지 않은 접근토큰"),
    ...

    private int statusCode;
    private final String rsp_code;
    private final String rsp_msg;
}

// 패턴 2: (code, message) — statusCode 미정의
// → 코드 문자열에서 숫자 패턴(예: "50001")을 자동 추론
public enum TokenErrorCode {
    INTERNAL_SERVER_ERROR_50001("50001", "시스템장애"),
    INVALID_TOKEN_UNREGISTERED("invalid_token", "토큰 발급내역이 없습니다."),
    ...

    private final String errCode;
    private final String errMsg;
}

// 패턴 3: 명시적 마킹 (선택) — 휴리스틱이 잡지 못하거나 카테고리/심각도 강제
@ErrorCode(category = "결제", severity = "CRITICAL")
public enum PaymentErrorCode { ... }
```

**검증 결과**: CruzAPIM의 16개 enum, 265개 에러코드를 코드 한 줄도 수정하지 않고 모두 자동 인식.

### 3.2 내장 웹 UI

- `/error-book/` 경로로 접속
- 에러코드 목록 테이블 (No., 코드, HTTP, 카테고리, 모듈, 메시지, 출처)
- 실시간 검색 (코드 / 메시지 / 출처 / 모듈 / 카테고리)
- 다중 필터 (카테고리, 모듈, HTTP 상태대역)
- **모듈별 그룹 뷰** ↔ 평면 뷰 전환
- 그룹 헤더에 그룹 번호 + 건수 + 출처 enum 클래스명 표시

### 3.3 룰 기반 자동 보강 (AI 미사용)

> 외부 API 의존을 제거하고 라이브러리 자체 룰만으로 보강. 데모 환경에서 네트워크 실패/응답 지연 영향이 없음.

- **HttpStatusEnricher**
  - 코드 문자열에서 HTTP 상태코드 추론 (`Cruz-Engine-40101` → 401, `50001` → 500)
  - HTTP 상태별 표준 명칭 매핑 (401 → "Unauthorized")
  - HTTP 상태별 일반 cause/solution 매핑 (401 → "인증 실패 — 유효한 토큰이...")
  - severity 자동 부여 (5xx → ERROR, 4xx → WARN, 2xx → INFO)
- **PrefixCategoryEnricher**
  - 코드 prefix 분석으로 모듈명 추출 (`Cruz-Engine-` → "Engine")
  - 토큰이 generic(ERR/EXCEPTION)이면 첫 토큰을 모듈로 (`COMMON-ERR-500` → "COMMON")
  - 코드 패턴 미매치 시 패키지 경로 fallback (`kr.co.direa.engine.exception.code.X` → "engine")
  - HTTP 상태 카테고리 매핑 (401 → "인증", 403 → "권한", 5xx → "서버 오류" 등)

### 3.4 문서 다운로드

#### CSV — 운영·고객사 전달용

- 모든 필드 포함 (No, code, httpStatusCode, httpStatusName, category, module, severity, message, cause, solution, sourceClass, sourceClassShort, sourceMember)
- **UTF-8 BOM** 부착 → 한국어판 Excel에서 한글 깨짐 없이 더블클릭으로 열림
- RFC 4180에 따라 콤마/큰따옴표/개행 escape
- 받는 쪽이 Excel에서 알아서 정렬·필터·피벗 가능 (운영팀/QA/고객사 친화적)

#### Word (.doc) — 정형 기술 문서 양식

**Apache POI 등 무거운 라이브러리 없이** Office HTML 호환 포맷으로 생성. Word가 `.doc`로 인식해 정상 열림. 사용자가 `.docx`로 저장 변환 가능.

문서 구조:
1. **표지** — 제목 / 부제 / Version / 발행일 / 조직 (yaml 메타데이터)
2. **제·개정 이력** — 5컬럼 표 (버전/개정일/내용/작성자/승인자)
3. **목차** — 본문 섹션 자동 생성
4. **1. 응답코드** — HTTP 상태별 분포 표
5. **2. 에러 응답 메시지 명세** — Body 스키마 + JSON 예시
6. **3. 에러 응답 코드** — 카테고리별 자동 분할 (3.1, 3.2, ...). 같은 HTTP 상태는 rowspan으로 묶어 표시 (페이지 경계에서 잘리지 않도록 18행 단위 chunk 분할)
7. **4. API 목록 연동 (확장)** — springdoc-openapi 통합 안내

#### HTML — 단일 페이지 사전 문서

- 모듈별 섹션 자동 분할 (1. Api, 2. COMMON, 3. ECHO, ..., 7. VALID)
- 행마다 전역 No. (1 ~ N)
- 자체 CSS 인라인, 단일 파일로 배포/공유 용이

#### 모듈별 필터링

`?module=<name>` 쿼리로 특정 모듈 에러코드만 추출:
```
GET /error-book/api/export/word?module=oauthserver
→ filename="error-book-oauthserver.doc"
```

UI에서 모듈 드롭다운을 선택하면 다운로드 버튼 URL이 자동으로 갱신됨.

---

## 4. 기술 구조

### 아키텍처 (실제 구현)

```
error-book-spring-boot-starter (jar)
├── annotation/
│   └── ErrorCode.java                     # 옵션 마킹 애노테이션
├── autoconfigure/
│   ├── ErrorBookAutoConfiguration.java    # Auto Config 진입점
│   └── ErrorBookProperties.java           # enabled / scanPackages / document
├── scanner/
│   └── EnumErrorCodeScanner.java          # 휴리스틱 스캐너 (핵심)
├── enrich/
│   ├── ErrorEnricher.java                 # 인터페이스
│   ├── HttpStatusEnricher.java            # 상태코드 → cause/severity
│   └── PrefixCategoryEnricher.java        # prefix → module/category
├── model/
│   └── ErrorCodeEntry.java                # 수집 모델
├── web/
│   └── ErrorBookController.java           # REST API + UI redirect
├── export/
│   ├── HtmlExporter.java                  # 단일 HTML
│   └── WordExporter.java                  # Office HTML 호환 .doc
├── ErrorBookRegistry.java                 # 중앙 레지스트리
└── resources/
    ├── META-INF/spring/...AutoConfiguration.imports
    └── META-INF/resources/error-book/     # 정적 UI (vanilla HTML/JS/CSS)
        ├── index.html
        ├── app.js
        └── style.css
```

### 기술 스택 (실제 채택)

| 구분 | 기술 | 선정 사유 |
|------|------|-----------|
| 빌드 | **Maven** | CruzAPIM 멀티모듈과 동일 환경 |
| 백엔드 | Spring Boot 3.5.6, Java 21 | CruzAPIM 본체와 버전 일치 |
| 스캐닝 | Spring `ClassPathScanningCandidateComponentProvider` + 휴리스틱 + Reflection | 외부 라이브러리(Reflections 등) 의존 없음 |
| 프론트엔드 | **vanilla HTML/JS/CSS** | React 빌드/번들링 단계 제거 → jar 자체에 정적 리소스로 내장. 의존성 0 |
| 자동 보강 | 룰 기반 (HTTP 상태 매핑, prefix 분석) | **AI 사용 안 함** — 외부 API 의존 제거 |
| 문서 출력 | HTML 인라인 / Office HTML 호환 .doc | Apache POI 없이 Word 호환. 의존성 무게 0 |

### 설정 (`application.yml`)

```yaml
error-book:
  enabled: true
  scan-packages:                # 비우면 @SpringBootApplication 패키지 자동
    - kr.co.direa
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

### 의존성 추가 (사용자 측)

```xml
<dependency>
    <groupId>kr.co.direa</groupId>
    <artifactId>error-book-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

---

## 5. 구현 결과 (3시간 스코프)

### 실제 구현 흐름

| Phase | 계획 | 실제 결과 |
|-------|------|-----------|
| 0. Maven Starter 셋업 | 20분 | ✅ pom.xml + AutoConfiguration imports |
| 1. 휴리스틱 스캐너 + REST API | 40분 | ✅ EnumErrorCodeScanner + Enricher 2종 + Controller |
| 2. 웹 UI (vanilla HTML/JS) | 40분 | ✅ 검색/필터/그룹뷰/번호 |
| 3. 룰 기반 보강 + 다운로드 | 50분 | ✅ HtmlExporter + WordExporter (Office HTML) |
| 4. CruzAPIM 적용 + 결과물 | 30분 | ✅ samples/demo-app에 16 enum 시뮬레이션, 265개 자동 수집 검증 |

### 변경된 결정 사항 (vs 초기 기획)

| 항목 | 초기 계획 | 실제 채택 | 사유 |
|------|-----------|-----------|------|
| 빌드 | Gradle | **Maven** | 사용자 결정 — CruzAPIM과 일치 |
| 프론트엔드 | React SPA | **vanilla HTML/JS** | 빌드 단계 제거, jar 단순 내장 |
| AI 설명 | Claude API on-demand | **룰 기반 Enricher** | 외부 의존 제거, 라이브러리 자체 가치 강조 |
| static final 상수 스캐너 | 포함 | **컷** | 시간 우선순위. enum이 CruzAPIM 패턴 100% 커버 |
| properties 스캐너 | 포함 | **컷** | 동상 |
| PDF 다운로드 | 시간 허용 시 | **Word(.doc) 대체** | iText 의존성 회피, Word가 기술 문서에 더 적합 |
| 실 적용 검증 | engine-mvc 직접 적용 | **samples/demo-app 시뮬레이션** | CruzAPIM 단독 기동의 외부 의존(DB, eureka 등) 회피 |

### 검증 결과

- **265개 에러코드 자동 수집** (CruzAPIM 16개 enum, 코드 무수정)
- 모듈 자동 분류: Engine 132 / oauthserver 62 / Api 33 / MOCK 12 / FALLBACK 7 / 외 5종
- HTTP 상태 분포 자동 매핑: 500=83, 400=36, 401=28, 403=18, 404=13, 429=12, 200=12, ...
- 카테고리 자동 분류: 인증 / 권한 / 요청 제한 / 리소스 없음 / 클라이언트 오류 / 서버 오류

---

## 6. 데모 시나리오

```
1. "기존 CruzAPIM 모듈에 의존성 한 줄을 추가합니다"
   → pom.xml에 <dependency> 한 블록

2. "애플리케이션을 기동합니다"
   → 콘솔: "ErrorBook: 265개 에러코드 수집 완료 (스캔 패키지: [kr.co.direa])"

3. "/error-book/ 으로 접속합니다"
   → 모듈별 그룹으로 묶여 표시 (1. Engine 132건, 2. oauthserver 62건, ...)
   → 행마다 No. 1 ~ 265
   → HTTP 상태 / 카테고리 / 모듈 자동 분류

4. "Cruz-Engine-40101 검색"
   → 실시간 필터링 + 검색어 하이라이팅

5. "모듈 필터로 'oauthserver' 선택 후 Word 다운로드"
   → error-book-oauthserver.doc (그 모듈 에러코드만)
   → 표지 / 제·개정 이력 / 목차 / 본문 자동 구성
   → Word에서 정상 열림, .docx로 저장 가능

6. "전체 모듈 통합 다운로드"
   → error-book.doc (모든 모듈 카테고리별 분할)
```

---

## 7. 확장 가능성 (향후)

- **springdoc-openapi 통합** — Spring Boot 컨트롤러의 API 명세를 OpenAPI JSON으로 추출 → "API 목록" 섹션 자동 생성. 현재는 안내 텍스트만 표시.
- **Spring REST Docs 통합** — 테스트 기반의 정확한 API 스펙을 본 문서에 결합
- **statusCode 외부 매핑** — enum 자체에 statusCode 필드가 없는 경우(OAuth 등) yaml로 클래스/코드값 단위 매핑 등록
- **에러코드 변경 이력 추적** — 빌드 간 추가/삭제/변경 자동 감지 → 제·개정 이력 표 자동 갱신
- **다국어 지원** — 메시지 번역 (한/영/일)
- **Slack 연동** — 새 에러코드 추가 시 알림
- **Confluence/Notion 자동 퍼블리싱**
- **PDF 다운로드** — iText / OpenPDF 기반
- **사내 Nexus 배포** — 다른 프로젝트에서 의존성 한 줄로 재사용
- **고객사별 문서 템플릿** — 표지·이력·목차 양식 커스터마이즈

---

## 8. 기대 효과

| 항목 | Before | After |
|------|--------|-------|
| 에러코드 전수 파악 | 소스 grep으로 수동 검색 | 앱 기동 시 자동 수집 (265건 자동) |
| 문서 동기화 | 코드 변경 후 수동 업데이트 | 코드 = 문서 (항상 최신) |
| 신규 인원 온보딩 | 선임에게 구두 질문 | `/error-book/` 자체 검색 |
| 고객사 기술지원 | 매번 에러코드 의미 설명 | 모듈별 Word 문서 다운로드해 전달 |
| 사이트 납품 문서 작성 | 수동으로 표지/이력/본문 작성 | yaml 메타데이터 입력 → 자동 생성 |
| 외부 API 의존 | (해당 없음) | **없음** — 라이브러리 자체 룰만 사용 |

---

## 9. 디렉토리 / 산출물

```
D:/codesprint/
├── pom.xml                                   # error-book-spring-boot-starter
├── README.md                                 # 사용 가이드
├── ErrorBook_기획서.md                       # 본 문서
├── src/main/...                              # starter 소스
├── samples/demo-app/                         # CruzAPIM 시뮬레이션 데모
│   ├── pom.xml
│   └── src/main/
│       ├── java/kr/co/direa/                 # CruzAPIM enum 16개 + DemoApplication
│       └── resources/application.yml         # 표지/이력 yaml
└── output/                                   # 미리 생성된 결과물
    ├── error-book-sample.doc                 # 전체 통합
    ├── error-book-oauthserver.doc            # 모듈 필터 적용
    └── error-book-sample.html                # HTML 다운로드
```

---

## 10. 작성

- 김지인 <jiin724@gmail.com>
- 최초 기획: 2026.05.06
- 구현 완료: 2026.05.06 (3시간 MVP)
