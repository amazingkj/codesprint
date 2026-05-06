package kr.co.direa.errorbook.enrich;

import kr.co.direa.errorbook.model.ErrorCodeEntry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class HttpStatusEnricherTest {

    private final HttpStatusEnricher enricher = new HttpStatusEnricher();

    @Test
    void infersStatusFromMixedCode() {
        ErrorCodeEntry e = entry("Cruz-Engine-40101", null, null);
        enricher.enrich(e);

        assertEquals(401, e.getStatusCode());
        assertEquals("Unauthorized", e.getHttpStatusName());
        assertEquals("WARN", e.getSeverity());
    }

    @Test
    void infersStatusFromPureNumeric() {
        ErrorCodeEntry e = entry("50001", null, null);
        enricher.enrich(e);

        assertEquals(500, e.getStatusCode());
        assertEquals("Internal Server Error", e.getHttpStatusName());
        assertEquals("ERROR", e.getSeverity());
    }

    @Test
    void severitySplitsAt400And500() {
        ErrorCodeEntry warn = entry("404", null, null);
        enricher.enrich(warn);
        assertEquals("WARN", warn.getSeverity());

        ErrorCodeEntry error = entry("503", null, null);
        enricher.enrich(error);
        assertEquals("ERROR", error.getSeverity());
    }

    @Test
    void doesNotOverrideExistingFields() {
        ErrorCodeEntry e = entry("50001", null, 200);
        e.setCause("preset cause");
        e.setSeverity("CRITICAL");

        enricher.enrich(e);

        assertEquals(200, e.getStatusCode());
        assertEquals("preset cause", e.getCause());
        assertEquals("CRITICAL", e.getSeverity());
    }

    @Test
    void leavesUnknownStatusUntouched() {
        ErrorCodeEntry e = entry("invalid_token", null, null);
        enricher.enrich(e);

        assertNull(e.getStatusCode());
        assertNull(e.getHttpStatusName());
        assertNull(e.getSeverity());
    }

    @Test
    void inferFromCodeRejectsTooFewDigits() {
        assertNull(HttpStatusEnricher.inferFromCode("ab12"));
        assertNull(HttpStatusEnricher.inferFromCode("xx"));
    }

    @Test
    void inferFromCodeRejectsOutOfRange() {
        // 999 < 600 OK, but 099 < 100 must not match
        assertNull(HttpStatusEnricher.inferFromCode("099foo"));
    }

    private static ErrorCodeEntry entry(String code, String message, Integer statusCode) {
        ErrorCodeEntry e = new ErrorCodeEntry();
        e.setCode(code);
        e.setMessage(message);
        e.setStatusCode(statusCode);
        return e;
    }
}
