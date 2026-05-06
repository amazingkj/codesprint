package kr.co.direa.errorbook;

import jakarta.annotation.PostConstruct;
import kr.co.direa.errorbook.autoconfigure.ErrorBookProperties;
import kr.co.direa.errorbook.enrich.ErrorEnricher;
import kr.co.direa.errorbook.model.ErrorCodeEntry;
import kr.co.direa.errorbook.scanner.EnumErrorCodeScanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfigurationPackages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 수집된 에러코드를 보관하는 중앙 레지스트리.
 * Bean 생성 직후 한 번 스캔/보강하고, 이후 컨트롤러는 이 레지스트리에서 조회만 한다.
 */
public class ErrorBookRegistry {

    private static final Logger log = LoggerFactory.getLogger(ErrorBookRegistry.class);

    private final ErrorBookProperties props;
    private final ConfigurableListableBeanFactory beanFactory;
    private final List<ErrorEnricher> enrichers;
    private List<ErrorCodeEntry> entries = Collections.emptyList();

    public ErrorBookRegistry(ErrorBookProperties props,
                             ConfigurableListableBeanFactory beanFactory,
                             List<ErrorEnricher> enrichers) {
        this.props = props;
        this.beanFactory = beanFactory;
        this.enrichers = enrichers;
    }

    @PostConstruct
    public void init() {
        List<String> packages = resolveScanPackages();
        if (packages.isEmpty()) {
            log.warn("ErrorBook: 스캔 대상 패키지가 없습니다. error-book.scan-packages를 설정하거나 @SpringBootApplication 위치를 확인하세요.");
            return;
        }

        EnumErrorCodeScanner scanner = new EnumErrorCodeScanner();
        List<ErrorCodeEntry> raw = scanner.scan(packages);

        for (ErrorCodeEntry entry : raw) {
            for (ErrorEnricher e : enrichers) {
                try {
                    e.enrich(entry);
                } catch (Throwable t) {
                    log.debug("ErrorBook: enricher 실패 {}: {}", e.getClass().getSimpleName(), t.getMessage());
                }
            }
        }
        entries = raw;
        log.info("ErrorBook: {}개 에러코드 수집 완료 (스캔 패키지: {})", raw.size(), packages);
    }

    public List<ErrorCodeEntry> all() {
        return new ArrayList<>(entries);
    }

    private List<String> resolveScanPackages() {
        List<String> configured = props.getScanPackages();
        if (configured != null && !configured.isEmpty()) return configured;
        try {
            return AutoConfigurationPackages.get(beanFactory);
        } catch (IllegalStateException e) {
            return Collections.emptyList();
        }
    }
}
