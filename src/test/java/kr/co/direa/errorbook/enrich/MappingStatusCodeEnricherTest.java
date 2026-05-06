package kr.co.direa.errorbook.enrich;

import kr.co.direa.errorbook.autoconfigure.ErrorBookProperties;
import kr.co.direa.errorbook.model.ErrorCodeEntry;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class MappingStatusCodeEnricherTest {

    @Test
    void appliesClassDefaultWhenStatusMissing() {
        MappingStatusCodeEnricher enricher = enricherWith(Map.of(
            "kr.co.direa.fixtures.TokenErrorCode", 401
        ));
        ErrorCodeEntry e = entry("invalid_token", "kr.co.direa.fixtures.TokenErrorCode", null);

        enricher.enrich(e);

        assertEquals(401, e.getStatusCode());
    }

    @Test
    void perCodeOverrideBeatsClassDefault() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("kr.co.direa.fixtures.TokenErrorCode", 500);
        map.put("invalid_token", 401);
        MappingStatusCodeEnricher enricher = enricherWith(map);

        ErrorCodeEntry e = entry("invalid_token", "kr.co.direa.fixtures.TokenErrorCode", null);
        enricher.enrich(e);

        assertEquals(401, e.getStatusCode());
    }

    @Test
    void yieldsToInferableCodeSoClassDefaultDoesNotOverride() {
        // "50001" is inferable as 500 — class default 401 must NOT override.
        MappingStatusCodeEnricher enricher = enricherWith(Map.of(
            "kr.co.direa.fixtures.TokenErrorCode", 401
        ));
        ErrorCodeEntry e = entry("50001", "kr.co.direa.fixtures.TokenErrorCode", null);

        enricher.enrich(e);

        // mapping enricher should leave it null so HttpStatusEnricher infers 500
        assertNull(e.getStatusCode());
    }

    @Test
    void perCodeOverrideStillWinsEvenWhenInferable() {
        // explicit per-code override should win over inference
        MappingStatusCodeEnricher enricher = enricherWith(Map.of(
            "50001", 503
        ));
        ErrorCodeEntry e = entry("50001", "kr.co.direa.fixtures.AnyClass", null);

        enricher.enrich(e);

        assertEquals(503, e.getStatusCode());
    }

    @Test
    void doesNotOverrideExistingStatus() {
        MappingStatusCodeEnricher enricher = enricherWith(Map.of(
            "kr.co.direa.fixtures.TokenErrorCode", 401
        ));
        ErrorCodeEntry e = entry("invalid_token", "kr.co.direa.fixtures.TokenErrorCode", 500);

        enricher.enrich(e);

        assertEquals(500, e.getStatusCode());
    }

    @Test
    void emptyMappingIsNoOp() {
        MappingStatusCodeEnricher enricher = enricherWith(Map.of());
        ErrorCodeEntry e = entry("invalid_token", "kr.co.direa.fixtures.TokenErrorCode", null);

        enricher.enrich(e);

        assertNull(e.getStatusCode());
    }

    @Test
    void runsBeforeHttpStatusEnricher() {
        // Mapping order(50) must be smaller than HttpStatus order(100)
        MappingStatusCodeEnricher mapping = enricherWith(Map.of());
        HttpStatusEnricher http = new HttpStatusEnricher();
        org.junit.jupiter.api.Assertions.assertTrue(mapping.getOrder() < http.getOrder());
    }

    private static MappingStatusCodeEnricher enricherWith(Map<String, Integer> map) {
        ErrorBookProperties props = new ErrorBookProperties();
        props.setStatusCodeMapping(new LinkedHashMap<>(map));
        return new MappingStatusCodeEnricher(props);
    }

    private static ErrorCodeEntry entry(String code, String sourceClass, Integer statusCode) {
        ErrorCodeEntry e = new ErrorCodeEntry();
        e.setCode(code);
        e.setSourceClass(sourceClass);
        e.setStatusCode(statusCode);
        return e;
    }
}
