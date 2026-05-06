package kr.co.direa.errorbook.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ConfigurationProperties(prefix = "error-book")
public class ErrorBookProperties {

    /** 라이브러리 활성화 여부 */
    private boolean enabled = true;

    /**
     * 스캔 대상 패키지 목록.
     * 비어있으면 @SpringBootApplication 위치의 패키지를 자동으로 사용한다.
     */
    private List<String> scanPackages = new ArrayList<>();

    /**
     * statusCode 외부 매핑.
     * key: enum FQCN(클래스 단위 default) 또는 코드값(per-code override, 우선순위 더 높음)
     * value: HTTP 상태코드
     * enum 자체에 statusCode 필드가 없는 경우(OAuth 등) 채워주는 용도.
     */
    private Map<String, Integer> statusCodeMapping = new LinkedHashMap<>();

    /** Word 다운로드 시 표지/이력에 사용되는 문서 메타데이터 */
    private Document document = new Document();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public List<String> getScanPackages() { return scanPackages; }
    public void setScanPackages(List<String> scanPackages) { this.scanPackages = scanPackages; }
    public Map<String, Integer> getStatusCodeMapping() { return statusCodeMapping; }
    public void setStatusCodeMapping(Map<String, Integer> statusCodeMapping) { this.statusCodeMapping = statusCodeMapping; }
    public Document getDocument() { return document; }
    public void setDocument(Document document) { this.document = document; }

    public static class Document {
        /** 표지 제목 */
        private String title = "에러 응답 코드 사전";
        /** 표지 부제 */
        private String subtitle = "";
        /** 버전 (표지 표기) */
        private String version = "1.0";
        /** 발행일 (표지 표기) */
        private String date = "";
        /** 조직/회사명 (표지 하단) */
        private String organization = "";

        /** 제·개정 이력 표 */
        private List<HistoryEntry> history = new ArrayList<>();

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getSubtitle() { return subtitle; }
        public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
        public String getVersion() { return version; }
        public void setVersion(String version) { this.version = version; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getOrganization() { return organization; }
        public void setOrganization(String organization) { this.organization = organization; }
        public List<HistoryEntry> getHistory() { return history; }
        public void setHistory(List<HistoryEntry> history) { this.history = history; }
    }

    public static class HistoryEntry {
        private String version = "";
        private String date = "";
        private String content = "";
        private String author = "";
        private String approver = "";

        public String getVersion() { return version; }
        public void setVersion(String version) { this.version = version; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }
        public String getApprover() { return approver; }
        public void setApprover(String approver) { this.approver = approver; }
    }
}
