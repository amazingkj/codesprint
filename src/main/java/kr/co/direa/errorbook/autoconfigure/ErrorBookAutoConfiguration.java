package kr.co.direa.errorbook.autoconfigure;

import kr.co.direa.errorbook.ErrorBookRegistry;
import kr.co.direa.errorbook.enrich.ErrorEnricher;
import kr.co.direa.errorbook.enrich.HttpStatusEnricher;
import kr.co.direa.errorbook.enrich.MappingStatusCodeEnricher;
import kr.co.direa.errorbook.enrich.PrefixCategoryEnricher;
import kr.co.direa.errorbook.export.CsvExporter;
import kr.co.direa.errorbook.export.HtmlExporter;
import kr.co.direa.errorbook.export.WordExporter;
import kr.co.direa.errorbook.web.ErrorBookController;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import java.util.List;

@AutoConfiguration
@EnableConfigurationProperties(ErrorBookProperties.class)
@ConditionalOnWebApplication
@ConditionalOnProperty(prefix = "error-book", name = "enabled", havingValue = "true", matchIfMissing = true)
public class ErrorBookAutoConfiguration {

    @Bean
    public MappingStatusCodeEnricher errorBookMappingStatusCodeEnricher(ErrorBookProperties properties) {
        return new MappingStatusCodeEnricher(properties);
    }

    @Bean
    public HttpStatusEnricher errorBookHttpStatusEnricher() {
        return new HttpStatusEnricher();
    }

    @Bean
    public PrefixCategoryEnricher errorBookPrefixCategoryEnricher() {
        return new PrefixCategoryEnricher();
    }

    @Bean
    public ErrorBookRegistry errorBookRegistry(ErrorBookProperties props,
                                               ConfigurableListableBeanFactory beanFactory,
                                               ObjectProvider<ErrorEnricher> enrichers) {
        List<ErrorEnricher> sorted = enrichers.orderedStream().toList();
        return new ErrorBookRegistry(props, beanFactory, sorted);
    }

    @Bean
    public HtmlExporter errorBookHtmlExporter() {
        return new HtmlExporter();
    }

    @Bean
    public WordExporter errorBookWordExporter(ErrorBookProperties properties) {
        return new WordExporter(properties);
    }

    @Bean
    public CsvExporter errorBookCsvExporter() {
        return new CsvExporter();
    }

    @Bean
    public ErrorBookController errorBookController(ErrorBookRegistry registry,
                                                    HtmlExporter htmlExporter,
                                                    WordExporter wordExporter,
                                                    CsvExporter csvExporter) {
        return new ErrorBookController(registry, htmlExporter, wordExporter, csvExporter);
    }
}
