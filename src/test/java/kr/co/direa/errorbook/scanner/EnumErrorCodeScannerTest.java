package kr.co.direa.errorbook.scanner;

import kr.co.direa.errorbook.model.ErrorCodeEntry;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnumErrorCodeScannerTest {

    private static final String FIXTURES_PKG = "kr.co.direa.errorbook.testfixtures";

    private static List<ErrorCodeEntry> scanned;
    private static Map<String, List<ErrorCodeEntry>> byClass;

    @BeforeAll
    static void scanOnce() {
        scanned = new EnumErrorCodeScanner().scan(List.of(FIXTURES_PKG));
        byClass = scanned.stream().collect(Collectors.groupingBy(ErrorCodeEntry::getSourceClassShort));
    }

    @Test
    void picksUpFullPattern() {
        List<ErrorCodeEntry> entries = byClass.get("FullPatternErrorCode");
        assertNotNull(entries, "FullPatternErrorCode 가 인식되어야 함");
        assertEquals(2, entries.size());

        ErrorCodeEntry unauthorized = entries.stream()
            .filter(e -> "UNAUTHORIZED".equals(e.getSourceMember())).findFirst().orElseThrow();
        assertEquals("TEST-40101", unauthorized.getCode());
        assertEquals("유효하지 않은 토큰", unauthorized.getMessage());
        assertEquals(401, unauthorized.getStatusCode(), "statusCode getter 가 추출되어야 함");
    }

    @Test
    void picksUpNoStatusPattern() {
        List<ErrorCodeEntry> entries = byClass.get("NoStatusErrorCode");
        assertNotNull(entries);
        assertEquals(2, entries.size());

        ErrorCodeEntry invalid = entries.stream()
            .filter(e -> "INVALID_TOKEN".equals(e.getSourceMember())).findFirst().orElseThrow();
        assertEquals("invalid_token", invalid.getCode());
        assertNull(invalid.getStatusCode(), "statusCode 필드가 없으면 스캐너 단계에선 비어있어야 함");
    }

    @Test
    void picksUpAnnotationMarkedEnumDespiteName() {
        List<ErrorCodeEntry> entries = byClass.get("MarkedThing");
        assertNotNull(entries, "@ErrorCode 마킹으로 잡혀야 함 (이름·패키지 휴리스틱은 둘 다 미적용)");
        assertEquals(1, entries.size());

        ErrorCodeEntry e = entries.get(0);
        assertEquals("PAY-9001", e.getCode());
        assertEquals("결제", e.getCategory(), "@ErrorCode(category=...) 가 반영되어야 함");
        assertEquals("CRITICAL", e.getSeverity(), "@ErrorCode(severity=...) 가 반영되어야 함");
    }

    @Test
    void skipsEnumWithoutCodeGetter() {
        // NotAnErrorCode 는 이름 휴리스틱은 통과하지만 code 추출 게터가 없어서 스킵되어야 함
        assertFalse(byClass.containsKey("NotAnErrorCode"),
            "code getter 없는 enum 은 결과에서 제외되어야 함");
    }

    @Test
    void doesNotPickUpUnrelatedEnum() {
        // PlainStatus 는 이름·패키지·애노테이션 어느 것에도 안 걸리므로 후보 자체에서 빠짐
        assertFalse(byClass.containsKey("PlainStatus"),
            "휴리스틱에 걸리지 않는 enum 은 수집되지 않아야 함");
    }

    @Test
    void recognizesAllExpectedFixtures() {
        // 회귀 가드 — fixture 추가 시 의도적으로 깨지게
        assertEquals(3, byClass.size(),
            "Full + NoStatus + Marked, 총 3개 fixture 만 통과해야 함. 실제: " + byClass.keySet());
    }

    @Test
    void blankPackageIsIgnored() {
        // null/blank 패키지가 NPE 없이 무시되는지 (실수로 yaml 빈 줄 들어가는 경우 대비)
        List<ErrorCodeEntry> r = new EnumErrorCodeScanner().scan(List.of("", FIXTURES_PKG));
        assertTrue(r.size() > 0);
    }
}
