package kr.co.direa.errorbook.web;

import kr.co.direa.errorbook.ErrorBookRegistry;
import kr.co.direa.errorbook.export.CsvExporter;
import kr.co.direa.errorbook.export.EntryDeduplicator;
import kr.co.direa.errorbook.export.HtmlExporter;
import kr.co.direa.errorbook.export.WordExporter;
import kr.co.direa.errorbook.model.ErrorCodeEntry;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/error-book")
public class ErrorBookController {

    private final ErrorBookRegistry registry;
    private final HtmlExporter htmlExporter;
    private final WordExporter wordExporter;
    private final CsvExporter csvExporter;

    public ErrorBookController(ErrorBookRegistry registry,
                               HtmlExporter htmlExporter,
                               WordExporter wordExporter,
                               CsvExporter csvExporter) {
        this.registry = registry;
        this.htmlExporter = htmlExporter;
        this.wordExporter = wordExporter;
        this.csvExporter = csvExporter;
    }

    @GetMapping({"", "/"})
    public ResponseEntity<Void> root() {
        return ResponseEntity.status(HttpStatus.FOUND)
            .location(URI.create("/error-book/index.html"))
            .build();
    }

    @GetMapping("/api/codes")
    public List<ErrorCodeEntry> codes() {
        return registry.all();
    }

    @GetMapping("/api/summary")
    public Map<String, Object> summary() {
        List<ErrorCodeEntry> all = registry.all();
        int duplicates = all.size() - EntryDeduplicator.dedupe(all).size();
        return Map.of(
            "total", all.size(),
            "duplicates", duplicates,
            "modules", all.stream()
                .map(ErrorCodeEntry::getModule)
                .filter(s -> s != null && !s.isEmpty())
                .distinct().sorted().toList(),
            "categories", all.stream()
                .map(ErrorCodeEntry::getCategory)
                .filter(s -> s != null && !s.isEmpty())
                .distinct().sorted().toList(),
            "sourceClasses", all.stream()
                .map(ErrorCodeEntry::getSourceClassShort)
                .filter(s -> s != null && !s.isEmpty())
                .distinct().sorted().toList()
        );
    }

    @GetMapping(value = "/api/export/html", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> exportHtml(@RequestParam(required = false) String module,
                                             @RequestParam(required = false, defaultValue = "false") boolean dedupe) {
        String filename = module != null && !module.isEmpty()
            ? "error-book-" + safeFilename(module) + ".html"
            : "error-book.html";
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
            .body(htmlExporter.export(prepareEntries(module, dedupe)));
    }

    @GetMapping(value = "/api/export/word")
    public ResponseEntity<byte[]> exportWord(@RequestParam(required = false) String module,
                                             @RequestParam(required = false, defaultValue = "false") boolean dedupe) {
        String filename = module != null && !module.isEmpty()
            ? "error-book-" + safeFilename(module) + ".doc"
            : "error-book.doc";
        byte[] body = wordExporter.export(prepareEntries(module, dedupe)).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_TYPE, "application/msword; charset=utf-8")
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
            .body(body);
    }

    @GetMapping(value = "/api/export/csv")
    public ResponseEntity<byte[]> exportCsv(@RequestParam(required = false) String module,
                                            @RequestParam(required = false, defaultValue = "false") boolean dedupe) {
        String filename = module != null && !module.isEmpty()
            ? "error-book-" + safeFilename(module) + ".csv"
            : "error-book.csv";
        byte[] body = csvExporter.export(prepareEntries(module, dedupe)).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_TYPE, "text/csv; charset=utf-8")
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
            .body(body);
    }

    private List<ErrorCodeEntry> prepareEntries(String module, boolean dedupe) {
        List<ErrorCodeEntry> filtered = filterByModule(module);
        return dedupe ? EntryDeduplicator.dedupe(filtered) : filtered;
    }

    private List<ErrorCodeEntry> filterByModule(String module) {
        if (module == null || module.isEmpty()) return registry.all();
        return registry.all().stream()
            .filter(e -> module.equals(e.getModule()))
            .toList();
    }

    private String safeFilename(String s) {
        return s.replaceAll("[^A-Za-z0-9_.-]", "_");
    }
}
