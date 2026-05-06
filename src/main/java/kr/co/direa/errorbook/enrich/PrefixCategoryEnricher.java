package kr.co.direa.errorbook.enrich;

import kr.co.direa.errorbook.model.ErrorCodeEntry;
import org.springframework.core.Ordered;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 코드 토큰과 패키지 경로를 함께 보고 module/category를 보강한다.
 *
 * 모듈 추출 우선순위:
 *  1. 코드 패턴 "{A}-{B}-{숫자포함}"에서 B (B가 generic이면 A)
 *  2. 패키지 경로에서 *.exception.code / *.error 등 suffix를 제거한 마지막 segment
 *
 * 카테고리 우선순위:
 *  1. HTTP 상태코드 그룹 (성공/인증/권한/...)
 *  2. 모듈명
 *  3. "분류 없음"
 */
public class PrefixCategoryEnricher implements ErrorEnricher, Ordered {

    /** "Cruz-Engine-40101" / "MOCK-ERR-5001" 등 마지막 토큰에 숫자가 포함된 형태 */
    private static final Pattern CODE_TOKENS = Pattern.compile("^([A-Za-z]+)[-_]([A-Za-z]+)[-_][A-Za-z0-9]*\\d+[A-Za-z0-9]*$");

    /** 두 번째 토큰이 ERR/ERROR/EXCEPTION 같은 일반 단어면 첫 토큰을 모듈로 */
    private static final Set<String> GENERIC_TOKENS = Set.of(
        "ERR", "ERROR", "EXCEPTION", "FAULT", "FAIL", "COMMON"
    );

    /** 패키지 끝의 메타 폴더 — 제거 후 그 앞 segment를 모듈로 사용 */
    private static final String[] PACKAGE_SUFFIXES = {
        ".exception.code", ".exception.errorcode",
        ".exception", ".error.code", ".error", ".errorcode"
    };

    @Override
    public void enrich(ErrorCodeEntry entry) {
        if (entry.getModule() == null) {
            String fromCode = inferModuleFromCode(entry.getCode());
            if (fromCode != null) {
                entry.setModule(fromCode);
            } else {
                String fromPkg = inferModuleFromPackage(entry.getSourceClass());
                if (fromPkg != null) entry.setModule(fromPkg);
            }
        }

        if (entry.getCategory() == null) {
            Integer status = entry.getStatusCode();
            if (status != null) {
                if (status >= 200 && status < 300) entry.setCategory("성공");
                else if (status == 401) entry.setCategory("인증");
                else if (status == 403) entry.setCategory("권한");
                else if (status == 404) entry.setCategory("리소스 없음");
                else if (status == 429) entry.setCategory("요청 제한");
                else if (status >= 400 && status < 500) entry.setCategory("클라이언트 오류");
                else if (status >= 500) entry.setCategory("서버 오류");
            }
            if (entry.getCategory() == null) {
                entry.setCategory(entry.getModule() != null ? entry.getModule() : "분류 없음");
            }
        }
    }

    private String inferModuleFromCode(String code) {
        if (code == null) return null;
        Matcher m = CODE_TOKENS.matcher(code);
        if (!m.matches()) return null;
        String t1 = m.group(1);
        String t2 = m.group(2);
        if (GENERIC_TOKENS.contains(t2.toUpperCase())) return t1;
        return t2;
    }

    private String inferModuleFromPackage(String fqcn) {
        if (fqcn == null) return null;
        int lastDot = fqcn.lastIndexOf('.');
        if (lastDot < 0) return null;
        String pkg = fqcn.substring(0, lastDot);
        for (String sfx : PACKAGE_SUFFIXES) {
            if (pkg.endsWith(sfx)) {
                pkg = pkg.substring(0, pkg.length() - sfx.length());
                break;
            }
        }
        int last = pkg.lastIndexOf('.');
        return last < 0 ? pkg : pkg.substring(last + 1);
    }

    @Override
    public int getOrder() {
        return 200;
    }
}
