package kr.co.direa.errorbook.export;

import kr.co.direa.errorbook.model.ErrorCodeEntry;

import java.util.List;

/**
 * 수집된 에러코드를 CSV로 내보낸다.
 *
 * - UTF-8 BOM(﻿) 선두에 부착 — 한국어판 Excel에서 한글 깨짐 방지
 * - 줄 구분자 CRLF — Excel/Windows 호환
 * - 모든 필드 포함 (No, code, httpStatusCode, httpStatusName, category, module,
 *   severity, message, cause, solution, sourceClass, sourceClassShort, sourceMember)
 * - RFC 4180에 따라 콤마/큰따옴표/개행 포함 시 "..."로 감싸고 내부 "는 ""로 escape
 */
public class CsvExporter {

    private static final String[] HEADERS = {
        "No", "code", "httpStatusCode", "httpStatusName",
        "category", "module", "severity",
        "message", "cause", "solution",
        "sourceClass", "sourceClassShort", "sourceMember"
    };

    public String export(List<ErrorCodeEntry> entries) {
        StringBuilder sb = new StringBuilder();
        sb.append('﻿');
        appendRow(sb, HEADERS);
        int no = 0;
        for (ErrorCodeEntry e : entries) {
            no++;
            appendRow(sb, new String[] {
                String.valueOf(no),
                e.getCode(),
                e.getStatusCode() == null ? "" : String.valueOf(e.getStatusCode()),
                e.getHttpStatusName(),
                e.getCategory(),
                e.getModule(),
                e.getSeverity(),
                e.getMessage(),
                e.getCause(),
                e.getSolution(),
                e.getSourceClass(),
                e.getSourceClassShort(),
                e.getSourceMember()
            });
        }
        return sb.toString();
    }

    private void appendRow(StringBuilder sb, String[] cols) {
        for (int i = 0; i < cols.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escape(cols[i]));
        }
        sb.append("\r\n");
    }

    private String escape(String value) {
        if (value == null) return "";
        boolean needsQuote =
            value.indexOf(',') >= 0 ||
            value.indexOf('"') >= 0 ||
            value.indexOf('\n') >= 0 ||
            value.indexOf('\r') >= 0;
        if (!needsQuote) return value;
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
