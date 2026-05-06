package kr.co.direa.errorbook.export;

import kr.co.direa.errorbook.autoconfigure.ErrorBookProperties;
import kr.co.direa.errorbook.autoconfigure.ErrorBookProperties.Document;
import kr.co.direa.errorbook.autoconfigure.ErrorBookProperties.HistoryEntry;
import kr.co.direa.errorbook.model.ErrorCodeEntry;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Word 호환 .doc 파일 생성기 (Apache POI 의존성 없이 Office HTML 호환 포맷).
 *
 * 문서 구조:
 *   1. 표지 (제목/버전/날짜/조직)
 *   2. 제·개정 이력 표
 *   3. 목차
 *   4. 응답코드 요약 (HTTP 상태별 분포)
 *   5. 에러 응답 메시지 명세 (Body 스키마 + JSON 예시)
 *   6. 에러 응답 코드 본문 (카테고리별 4.1, 4.2 ... 분할)
 *   7. API 목록 연동 (확장 안내)
 */
public class WordExporter {

    /** HTTP 상태 카테고리의 권장 표시 순서 */
    private static final List<String> CATEGORY_ORDER = List.of(
        "성공", "인증", "권한", "리소스 없음", "요청 제한",
        "클라이언트 오류", "서버 오류", "분류 없음"
    );

    private final ErrorBookProperties properties;

    public WordExporter(ErrorBookProperties properties) {
        this.properties = properties;
    }

    public String export(List<ErrorCodeEntry> entries) {
        Document doc = properties.getDocument();
        StringBuilder sb = new StringBuilder();

        sb.append(officeHtmlHead(doc.getTitle()));
        sb.append("<body><div class=\"WordSection1\">");

        appendCover(sb, doc);
        pageBreak(sb);

        appendHistory(sb, doc);
        pageBreak(sb);

        LinkedHashMap<String, List<ErrorCodeEntry>> sections = groupByCategory(entries);
        appendToc(sb, sections);
        pageBreak(sb);

        appendResponseCodeSummary(sb, entries);
        appendBodySchema(sb);
        appendErrorResponseSections(sb, sections);
        appendApiListNote(sb);

        sb.append("</div></body></html>");
        return sb.toString();
    }

    // ───────── 표지 ─────────
    private void appendCover(StringBuilder sb, Document doc) {
        sb.append("<div class=\"cover\">");
        sb.append("<div class=\"cover-title\">").append(esc(doc.getTitle())).append("</div>");
        if (notBlank(doc.getSubtitle())) {
            sb.append("<div class=\"cover-sub\">").append(esc(doc.getSubtitle())).append("</div>");
        }
        sb.append("<div class=\"cover-version\">Version ").append(esc(doc.getVersion())).append("</div>");
        if (notBlank(doc.getDate())) {
            sb.append("<div class=\"cover-date\">").append(esc(doc.getDate())).append("</div>");
        }
        if (notBlank(doc.getOrganization())) {
            sb.append("<div class=\"cover-org\">").append(esc(doc.getOrganization())).append("</div>");
        }
        sb.append("</div>");
    }

    // ───────── 제·개정 이력 ─────────
    private void appendHistory(StringBuilder sb, Document doc) {
        sb.append("<h2 class=\"plain-h\">제·개정 이력</h2>");
        sb.append("<table class=\"history\">");
        sb.append("<thead><tr>")
          .append("<th>버전</th><th>개정일</th><th>개정 내용</th><th>작성자</th><th>승인자</th>")
          .append("</tr></thead><tbody>");
        List<HistoryEntry> hist = doc.getHistory() == null ? List.of() : doc.getHistory();
        if (hist.isEmpty()) {
            for (int i = 0; i < 5; i++) {
                sb.append("<tr><td>&nbsp;</td><td></td><td></td><td></td><td></td></tr>");
            }
        } else {
            for (HistoryEntry h : hist) {
                sb.append("<tr>")
                  .append("<td>").append(esc(h.getVersion())).append("</td>")
                  .append("<td>").append(esc(h.getDate())).append("</td>")
                  .append("<td>").append(esc(h.getContent())).append("</td>")
                  .append("<td>").append(esc(h.getAuthor())).append("</td>")
                  .append("<td>").append(esc(h.getApprover())).append("</td>")
                  .append("</tr>");
            }
        }
        sb.append("</tbody></table>");
    }

    // ───────── 목차 ─────────
    private void appendToc(StringBuilder sb, Map<String, List<ErrorCodeEntry>> sections) {
        sb.append("<h2 class=\"plain-h toc-h\">목&nbsp;&nbsp;차</h2>");
        sb.append("<div class=\"toc\">");
        sb.append("<p class=\"toc1\">1. 응답코드</p>");
        sb.append("<p class=\"toc1\">2. 에러 응답 메시지 명세</p>");
        sb.append("<p class=\"toc2\">2.1 Body</p>");
        sb.append("<p class=\"toc2\">2.2 응답 메시지</p>");
        sb.append("<p class=\"toc1\">3. 에러 응답 코드</p>");
        int idx = 1;
        for (String cat : sections.keySet()) {
            sb.append("<p class=\"toc2\">3.").append(idx++).append(" ").append(esc(cat)).append("</p>");
        }
        sb.append("<p class=\"toc1\">4. API 목록 연동 (확장)</p>");
        sb.append("</div>");
    }

    // ───────── 1. 응답코드 ─────────
    private void appendResponseCodeSummary(StringBuilder sb, List<ErrorCodeEntry> entries) {
        sb.append("<h2>1. 응답코드</h2>");
        sb.append("<p>□ 서비스 응답 코드</p>");
        sb.append("<table class=\"summary-table\">");
        sb.append("<thead><tr>")
          .append("<th class=\"col-summary-http\">HTTP 상태코드</th>")
          .append("<th class=\"col-summary-rc\">응답코드 (response_code)</th>")
          .append("<th class=\"col-summary-cnt\">건수</th>")
          .append("<th class=\"col-summary-desc\">설명</th>")
          .append("</tr></thead><tbody>");

        Map<Integer, Long> byStatus = entries.stream()
            .filter(e -> e.getStatusCode() != null)
            .collect(Collectors.groupingBy(ErrorCodeEntry::getStatusCode, TreeMap::new, Collectors.counting()));

        for (Map.Entry<Integer, Long> es : byStatus.entrySet()) {
            int s = es.getKey();
            String name = httpStatusName(s);
            String desc = s < 300 ? "정상" : s < 500 ? "클라이언트 오류" : "서버 오류";
            sb.append("<tr>")
              .append("<td>").append(s).append(" (").append(esc(name)).append(")</td>")
              .append("<td>").append(s).append("</td>")
              .append("<td>").append(es.getValue()).append("건</td>")
              .append("<td>").append(esc(desc)).append("</td>")
              .append("</tr>");
        }
        long noStatus = entries.stream().filter(e -> e.getStatusCode() == null).count();
        if (noStatus > 0) {
            sb.append("<tr>")
              .append("<td>-</td><td>-</td><td>").append(noStatus).append("건</td>")
              .append("<td>HTTP 상태코드 미지정</td>")
              .append("</tr>");
        }
        sb.append("</tbody></table>");
    }

    // ───────── 2. 에러 응답 메시지 명세 ─────────
    private void appendBodySchema(StringBuilder sb) {
        sb.append("<h2>2. 에러 응답 메시지 명세</h2>");
        sb.append("<h3>2.1 Body</h3>");
        sb.append("<table>");
        sb.append("<thead><tr><th>항목</th><th>필수</th><th>TYPE (길이)</th><th>설명</th></tr></thead>");
        sb.append("<tbody>");
        sb.append("<tr><td>code</td><td>Y</td><td>VARCHAR2(200)</td><td>응답 에러 코드</td></tr>");
        sb.append("<tr><td>message</td><td>N</td><td>VARCHAR2(500)</td><td>응답 에러 메시지</td></tr>");
        sb.append("<tr><td>statusCode</td><td>N</td><td>NUMBER</td><td>HTTP 상태 코드</td></tr>");
        sb.append("</tbody></table>");

        sb.append("<h3>2.2 응답 메시지</h3>");
        sb.append("<p>오류 발생 시 다음과 같은 JSON 형식으로 응답합니다.</p>");
        sb.append("<p><b>JSON</b></p>");
        sb.append("<pre class=\"json\">{\n  \"code\": \"에러 코드\",\n  \"message\": \"에러 메시지\"\n}</pre>");
    }

    // ───────── 3. 에러 응답 코드 본문 ─────────
    private void appendErrorResponseSections(StringBuilder sb, Map<String, List<ErrorCodeEntry>> sections) {
        sb.append("<h2>3. 에러 응답 코드</h2>");
        int n = 1;
        for (Map.Entry<String, List<ErrorCodeEntry>> sec : sections.entrySet()) {
            sb.append("<h3>3.").append(n++).append(" ").append(esc(sec.getKey())).append("</h3>");
            appendCodeTable(sb, sec.getValue());
        }
    }

    /**
     * 큰 rowspan을 가진 셀이 Word에서 페이지를 가로질러 잘리는 문제를 막기 위해
     * 한 그룹의 행 수를 이 값으로 끊는다. 같은 status 라벨이 다음 청크의 첫 행에 반복 표기된다.
     */
    private static final int MAX_ROWSPAN = 18;

    private void appendCodeTable(StringBuilder sb, List<ErrorCodeEntry> entries) {
        List<ErrorCodeEntry> sorted = entries.stream()
            .sorted(Comparator
                .comparing((ErrorCodeEntry e) -> e.getStatusCode() == null ? Integer.MAX_VALUE : e.getStatusCode())
                .thenComparing(e -> e.getCode() == null ? "" : e.getCode()))
            .toList();

        sb.append("<table class=\"code-table\">");
        sb.append("<thead><tr>")
          .append("<th class=\"col-http\">HTTP 상태코드</th>")
          .append("<th class=\"col-code\">에러 코드</th>")
          .append("<th class=\"col-msg\">에러 메시지</th>")
          .append("</tr></thead><tbody>");

        // status별로 묶고, 한 그룹이 MAX_ROWSPAN을 넘으면 chunk로 끊는다.
        LinkedHashMap<Integer, List<ErrorCodeEntry>> byStatus = sorted.stream()
            .collect(Collectors.groupingBy(
                e -> e.getStatusCode() == null ? -1 : e.getStatusCode(),
                LinkedHashMap::new, Collectors.toList()));

        for (Map.Entry<Integer, List<ErrorCodeEntry>> grp : byStatus.entrySet()) {
            int statusKey = grp.getKey();
            List<ErrorCodeEntry> list = grp.getValue();
            String label = statusKey >= 0 ? statusKey + "<br>(" + esc(httpStatusName(statusKey)) + ")" : "-";

            for (int offset = 0; offset < list.size(); offset += MAX_ROWSPAN) {
                int end = Math.min(offset + MAX_ROWSPAN, list.size());
                int chunkSize = end - offset;
                for (int i = offset; i < end; i++) {
                    ErrorCodeEntry e = list.get(i);
                    sb.append("<tr>");
                    if (i == offset) {
                        sb.append("<td rowspan=\"").append(chunkSize).append("\" class=\"http-cell\">")
                          .append(label).append("</td>");
                    }
                    sb.append("<td><span class=\"code\">").append(breakable(nz(e.getCode()))).append("</span></td>");
                    sb.append("<td>").append(esc(nz(e.getMessage()))).append("</td>");
                    sb.append("</tr>");
                }
            }
        }
        sb.append("</tbody></table>");
    }

    // ───────── 4. API 목록 연동 안내 ─────────
    private void appendApiListNote(StringBuilder sb) {
        sb.append("<h2>4. API 목록 연동 (확장)</h2>");
        sb.append("<p>본 라이브러리는 클래스패스의 enum 에러코드 자동 수집에 집중합니다. ")
          .append("API 목록(엔드포인트 명세)은 별도 라이브러리와의 통합으로 자동화할 수 있습니다.</p>");
        sb.append("<table>");
        sb.append("<thead><tr><th>통합 대상</th><th>설명</th></tr></thead><tbody>");
        sb.append("<tr><td>springdoc-openapi</td>")
          .append("<td>Spring Boot 컨트롤러의 매핑/요청·응답 스키마를 OpenAPI 3.0 명세로 추출 → ")
          .append("ErrorBook이 OpenAPI JSON을 읽어 'API 목록' 섹션을 자동 생성</td></tr>");
        sb.append("<tr><td>Spring REST Docs</td>")
          .append("<td>테스트 기반의 정확한 API 스펙을 끌어와 본 문서에 합치기</td></tr>");
        sb.append("</tbody></table>");
    }

    // ───────── 카테고리 정렬 ─────────
    private LinkedHashMap<String, List<ErrorCodeEntry>> groupByCategory(List<ErrorCodeEntry> entries) {
        Map<String, List<ErrorCodeEntry>> grouped = entries.stream()
            .collect(Collectors.groupingBy(
                e -> e.getCategory() == null || e.getCategory().isEmpty() ? "분류 없음" : e.getCategory()));

        LinkedHashMap<String, List<ErrorCodeEntry>> out = new LinkedHashMap<>();
        for (String c : CATEGORY_ORDER) {
            if (grouped.containsKey(c)) out.put(c, grouped.get(c));
        }
        grouped.entrySet().stream()
            .filter(e -> !out.containsKey(e.getKey()))
            .sorted(Map.Entry.comparingByKey())
            .forEach(e -> out.put(e.getKey(), e.getValue()));
        return out;
    }

    // ───────── 헤더/스타일 ─────────
    private String officeHtmlHead(String title) {
        return "<html xmlns:o=\"urn:schemas-microsoft-com:office:office\" "
            + "xmlns:w=\"urn:schemas-microsoft-com:office:word\" "
            + "xmlns=\"http://www.w3.org/TR/REC-html40\">"
            + "<head>"
            + "<meta http-equiv=\"Content-Type\" content=\"application/vnd.ms-word; charset=utf-8\">"
            + "<meta name=\"ProgId\" content=\"Word.Document\">"
            + "<meta name=\"Generator\" content=\"Microsoft Word 15\">"
            + "<meta name=\"Originator\" content=\"Microsoft Word 15\">"
            + "<title>" + esc(title) + "</title>"
            + "<!--[if gte mso 9]><xml>"
            + "<w:WordDocument><w:View>Print</w:View><w:Zoom>100</w:Zoom>"
            + "<w:DoNotOptimizeForBrowser/></w:WordDocument>"
            + "</xml><![endif]-->"
            + "<style>"
            + "@page WordSection1 { size: A4; margin: 1in 0.8in; mso-page-orientation: portrait; }"
            + "div.WordSection1 { page: WordSection1; }"
            + "body { font-family: '맑은 고딕', 'Malgun Gothic', sans-serif; font-size: 10pt; color: #1f2937; }"
            + ".cover { text-align: center; padding-top: 140pt; }"
            + ".cover-title { font-size: 28pt; font-weight: bold; color: #111; margin-bottom: 16pt; }"
            + ".cover-sub { font-size: 16pt; color: #444; margin-bottom: 80pt; }"
            + ".cover-version { font-size: 13pt; margin-top: 80pt; color: #333; }"
            + ".cover-date { font-size: 12pt; margin-top: 6pt; color: #555; }"
            + ".cover-org { font-size: 11pt; margin-top: 60pt; color: #666; }"
            + "h2 { font-size: 14pt; color: #1e3a8a; background: #eff6ff; "
            + "padding: 6pt 10pt; border-left: 4pt solid #2563eb; margin: 22pt 0 8pt; }"
            + "h2.plain-h { background: transparent; border-left: none; color: #111; "
            + "font-size: 16pt; text-align: center; padding: 8pt 0; }"
            + "h2.toc-h { font-size: 18pt; letter-spacing: 4pt; }"
            + "h3 { font-size: 11.5pt; color: #1e40af; margin: 14pt 0 6pt; }"
            + "table { border-collapse: collapse; width: 100%; margin-bottom: 8pt; "
            + "table-layout: fixed; mso-table-lspace: 0pt; mso-table-rspace: 0pt; }"
            + "tr { page-break-inside: avoid; mso-yfti-irow:0; }"
            + "th, td { border: 0.75pt solid #94a3b8; padding: 4pt 6pt; "
            + "font-size: 9.5pt; vertical-align: middle; "
            + "word-break: keep-all; overflow-wrap: break-word; }"
            + "h2, h3 { word-break: keep-all; }"
            + "td .code, td .src { word-break: break-all; overflow-wrap: anywhere; }"
            + "th { background: #e2e8f0; font-weight: bold; text-align: center; }"
            + ".history th, .history td { text-align: center; }"
            + ".http-cell { text-align: center; vertical-align: middle; "
            + "background: #f8fafc; font-weight: bold; }"
            + ".col-http { width: 20%; } .col-code { width: 32%; } "
            + ".col-msg { width: 48%; }"
            + ".col-summary-http { width: 28%; } .col-summary-rc { width: 22%; } "
            + ".col-summary-cnt { width: 12%; } .col-summary-desc { width: 38%; }"
            + ".code { font-family: Consolas, 'Courier New', monospace; "
            + "font-weight: bold; color: #0b5cad; font-size: 9.5pt; }"
            + ".src { color: #64748b; font-size: 8pt; line-height: 1.35; }"
            + ".toc { padding: 0 24pt; }"
            + ".toc1 { font-size: 11pt; font-weight: bold; margin: 8pt 0 4pt; }"
            + ".toc2 { font-size: 10pt; padding-left: 16pt; margin: 4pt 0; color: #475569; }"
            + "pre.json { background: #f8fafc; border: 0.5pt solid #cbd5e1; "
            + "padding: 8pt 10pt; font-family: Consolas, monospace; font-size: 9.5pt; "
            + "white-space: pre-wrap; }"
            + "</style></head>";
    }

    private void pageBreak(StringBuilder sb) {
        sb.append("<br clear=\"all\" style=\"mso-special-character:line-break;page-break-before:always\">");
    }

    private String httpStatusName(int s) {
        return switch (s) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 206 -> "Partial Content";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 405 -> "Method Not Allowed";
            case 406 -> "Not Acceptable";
            case 409 -> "Conflict";
            case 415 -> "Unsupported Media Type";
            case 429 -> "Too Many Requests";
            case 500 -> "Internal Server Error";
            case 502 -> "Bad Gateway";
            case 503 -> "Service Unavailable";
            case 504 -> "Gateway Timeout";
            default -> "";
        };
    }

    private boolean notBlank(String s) {
        return s != null && !s.isEmpty();
    }

    private String nz(String s) {
        return s == null ? "" : s;
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;");
    }

    /**
     * 영문 식별자(_ . -)에 zero-width-space를 삽입해 Word가 셀 폭을 넘기 전에
     * 자연스럽게 줄바꿈할 수 있도록 break point를 만들어준다.
     * Word HTML은 word-break: break-all을 완벽 지원하지 않아 zero-width-space가 더 안정적.
     */
    private String breakable(String s) {
        if (s == null) return "";
        String e = esc(s);
        return e.replace("_", "_​")
            .replace(".", ".​")
            .replace("-", "-​");
    }
}
