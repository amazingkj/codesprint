package kr.co.direa.errorbook.export;

import kr.co.direa.errorbook.model.ErrorCodeEntry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * 같은 (code, message) 쌍이 여러 enum 클래스에 흩어져 있을 때 한 행으로 합쳐 보여주기 위한 유틸.
 *
 * 첫 등장 entry의 카테고리/모듈/HTTP 등 부가 정보를 그대로 사용하고, sourceClass·sourceClassShort·
 * sourceMember 만 distinct join 해서 출력 단에서 묶어서 표기한다.
 */
public final class EntryDeduplicator {

    private static final String SEP = ", ";

    private EntryDeduplicator() {}

    public static List<ErrorCodeEntry> dedupe(List<ErrorCodeEntry> entries) {
        if (entries == null || entries.isEmpty()) return entries;

        LinkedHashMap<String, ErrorCodeEntry> head = new LinkedHashMap<>();
        Map<String, LinkedHashSet<String>> classes = new LinkedHashMap<>();
        Map<String, LinkedHashSet<String>> classesShort = new LinkedHashMap<>();
        Map<String, LinkedHashSet<String>> members = new LinkedHashMap<>();

        for (ErrorCodeEntry e : entries) {
            String key = key(e);
            if (!head.containsKey(key)) {
                head.put(key, copy(e));
                classes.put(key, new LinkedHashSet<>());
                classesShort.put(key, new LinkedHashSet<>());
                members.put(key, new LinkedHashSet<>());
            }
            if (e.getSourceClass() != null) classes.get(key).add(e.getSourceClass());
            if (e.getSourceClassShort() != null) classesShort.get(key).add(e.getSourceClassShort());
            if (e.getSourceMember() != null) members.get(key).add(e.getSourceMember());
        }

        List<ErrorCodeEntry> out = new ArrayList<>(head.size());
        for (Map.Entry<String, ErrorCodeEntry> en : head.entrySet()) {
            ErrorCodeEntry e = en.getValue();
            String k = en.getKey();
            e.setSourceClass(join(classes.get(k)));
            e.setSourceClassShort(join(classesShort.get(k)));
            e.setSourceMember(join(members.get(k)));
            out.add(e);
        }
        return out;
    }

    private static String key(ErrorCodeEntry e) {
        return (e.getCode() == null ? "" : e.getCode())
            + ""
            + (e.getMessage() == null ? "" : e.getMessage());
    }

    private static String join(LinkedHashSet<String> set) {
        if (set == null || set.isEmpty()) return null;
        return String.join(SEP, set);
    }

    private static ErrorCodeEntry copy(ErrorCodeEntry s) {
        ErrorCodeEntry t = new ErrorCodeEntry();
        t.setCode(s.getCode());
        t.setMessage(s.getMessage());
        t.setStatusCode(s.getStatusCode());
        t.setCategory(s.getCategory());
        t.setSeverity(s.getSeverity());
        t.setCause(s.getCause());
        t.setSolution(s.getSolution());
        t.setSourceClass(s.getSourceClass());
        t.setSourceMember(s.getSourceMember());
        t.setSourceClassShort(s.getSourceClassShort());
        t.setHttpStatusName(s.getHttpStatusName());
        t.setModule(s.getModule());
        return t;
    }
}