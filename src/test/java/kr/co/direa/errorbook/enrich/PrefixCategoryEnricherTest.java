package kr.co.direa.errorbook.enrich;

import kr.co.direa.errorbook.model.ErrorCodeEntry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrefixCategoryEnricherTest {

    private final PrefixCategoryEnricher enricher = new PrefixCategoryEnricher();

    @Test
    void extractsModuleFromCodeSecondToken() {
        ErrorCodeEntry e = entry("Cruz-Engine-40101", "kr.co.direa.engine.exception.code.EngineCode", null);
        enricher.enrich(e);
        assertEquals("Engine", e.getModule());
    }

    @Test
    void extractsModuleFromCodeFirstTokenWhenSecondIsGeneric() {
        ErrorCodeEntry e = entry("MOCK-ERR-5001", "kr.co.direa.mockserver.exception.code.ResponseCode", null);
        enricher.enrich(e);
        assertEquals("MOCK", e.getModule());
    }

    @Test
    void fallsBackToPackageWhenCodeHasNoTokens() {
        ErrorCodeEntry e = entry("invalid_token",
            "kr.co.direa.oauthserver.exception.code.TokenErrorCode", null);
        enricher.enrich(e);
        assertEquals("oauthserver", e.getModule());
    }

    @Test
    void categoryAuthFor401() {
        ErrorCodeEntry e = entry("invalid_token", "kr.co.direa.oauthserver.exception.code.TokenErrorCode", 401);
        enricher.enrich(e);
        assertEquals("인증", e.getCategory());
    }

    @Test
    void categoryServerErrorFor5xx() {
        ErrorCodeEntry e = entry("Cruz-Engine-50001", "kr.co.direa.engine.exception.code.EngineCode", 500);
        enricher.enrich(e);
        assertEquals("서버 오류", e.getCategory());
    }

    @Test
    void categoryFallsBackToModuleWhenNoStatus() {
        ErrorCodeEntry e = entry("invalid_token", "kr.co.direa.oauthserver.exception.code.TokenErrorCode", null);
        enricher.enrich(e);
        assertEquals("oauthserver", e.getCategory());
    }

    @Test
    void doesNotOverridePresetCategory() {
        ErrorCodeEntry e = entry("Cruz-Engine-40101", "kr.co.direa.engine.exception.code.EngineCode", 401);
        e.setCategory("결제");
        enricher.enrich(e);
        assertEquals("결제", e.getCategory());
    }

    private static ErrorCodeEntry entry(String code, String sourceClass, Integer statusCode) {
        ErrorCodeEntry e = new ErrorCodeEntry();
        e.setCode(code);
        e.setSourceClass(sourceClass);
        e.setStatusCode(statusCode);
        return e;
    }
}
