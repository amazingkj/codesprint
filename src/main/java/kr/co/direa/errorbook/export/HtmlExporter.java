package kr.co.direa.errorbook.export;

import kr.co.direa.errorbook.model.ErrorCodeEntry;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HtmlExporter {

    public String export(List<ErrorCodeEntry> entries) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"ko\"><head>")
          .append("<meta charset=\"UTF-8\">")
          .append("<title>ErrorBook — 에러코드 사전</title>")
          .append("<style>")
          .append("body{font-family:-apple-system,'Segoe UI',Helvetica,Arial,sans-serif;background:#fafafa;color:#222;margin:0;padding:32px;}")
          .append("h1{font-size:24px;margin:0 0 8px;}")
          .append(".meta{color:#666;font-size:13px;margin-bottom:24px;}")
          .append("h2{font-size:15px;margin:28px 0 8px;color:#1e3a8a;background:#eff6ff;padding:8px 12px;border-left:4px solid #2563eb;}")
          .append("h2 small{color:#475569;font-weight:500;font-size:12px;margin-left:8px;}")
          .append("table{border-collapse:collapse;width:100%;table-layout:fixed;background:#fff;box-shadow:0 1px 3px rgba(0,0,0,.08);margin-bottom:8px;}")
          .append("th,td{border-bottom:1px solid #eee;padding:9px 12px;text-align:left;font-size:13px;vertical-align:top;word-wrap:break-word;overflow-wrap:anywhere;}")
          .append("th{background:#f4f6f8;font-weight:600;font-size:12px;color:#444;}")
          .append("tr:hover{background:#fafbfc;}")
          .append(".no{font-family:'Consolas','Menlo',monospace;color:#94a3b8;text-align:right;}")
          .append(".code{font-family:'Consolas','Menlo',monospace;font-weight:600;color:#0b5cad;word-break:break-all;}")
          .append(".status{display:inline-block;padding:2px 8px;border-radius:10px;font-size:11px;font-weight:600;white-space:nowrap;}")
          .append(".s2xx{background:#e6f6e6;color:#1a7a1a;}.s4xx{background:#fff4d6;color:#a05a00;}.s5xx{background:#fde2e2;color:#a31515;}")
          .append(".cat{display:inline-block;padding:2px 8px;border-radius:4px;background:#eef;color:#335;font-size:11px;}")
          .append(".dim{color:#888;font-size:12px;}")
          .append("</style></head><body>");

        sb.append("<h1>ErrorBook — 에러코드 사전</h1>");
        sb.append("<div class=\"meta\">총 ").append(entries.size())
          .append("개의 에러코드 · 자동 수집됨</div>");

        Map<String, List<ErrorCodeEntry>> groups = new LinkedHashMap<>();
        entries.stream()
            .sorted((a, b) -> {
                String ma = a.getModule() == null ? "기타" : a.getModule();
                String mb = b.getModule() == null ? "기타" : b.getModule();
                return ma.compareTo(mb);
            })
            .forEach(e -> {
                String key = e.getModule() == null ? "기타" : e.getModule();
                groups.computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(e);
            });

        int sectionNo = 0;
        int globalNo = 0;
        for (Map.Entry<String, List<ErrorCodeEntry>> g : groups.entrySet()) {
            sectionNo++;
            sb.append("<h2>").append(sectionNo).append(". ").append(esc(g.getKey()))
              .append(" <small>").append(g.getValue().size()).append("건</small></h2>");
            sb.append("<table>")
              .append("<colgroup>")
              .append("<col style=\"width:48px\">")
              .append("<col style=\"width:22%\">")
              .append("<col style=\"width:160px\">")
              .append("<col style=\"width:10%\">")
              .append("<col>")
              .append("<col style=\"width:16%\">")
              .append("</colgroup>")
              .append("<thead><tr>")
              .append("<th class=\"no\">No.</th>")
              .append("<th>코드</th><th>HTTP</th><th>카테고리</th><th>메시지</th><th>출처</th>")
              .append("</tr></thead><tbody>");
            for (ErrorCodeEntry e : g.getValue()) {
                globalNo++;
                sb.append("<tr>");
                sb.append("<td class=\"no\">").append(globalNo).append("</td>");
                sb.append("<td><span class=\"code\">").append(esc(e.getCode())).append("</span></td>");
                sb.append("<td>").append(httpBadge(e.getStatusCode(), e.getHttpStatusName())).append("</td>");
                sb.append("<td><span class=\"cat\">").append(esc(nz(e.getCategory()))).append("</span></td>");
                sb.append("<td>").append(esc(nz(e.getMessage()))).append("</td>");
                sb.append("<td><span class=\"dim\">").append(esc(nz(e.getSourceClassShort())))
                  .append(".").append(esc(nz(e.getSourceMember()))).append("</span></td>");
                sb.append("</tr>");
            }
            sb.append("</tbody></table>");
        }
        sb.append("</body></html>");
        return sb.toString();
    }

    private String httpBadge(Integer status, String name) {
        if (status == null) return "";
        String cls = status >= 500 ? "s5xx" : status >= 400 ? "s4xx" : "s2xx";
        return "<span class=\"status " + cls + "\">" + status + (name != null ? " " + esc(name) : "") + "</span>";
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
}
