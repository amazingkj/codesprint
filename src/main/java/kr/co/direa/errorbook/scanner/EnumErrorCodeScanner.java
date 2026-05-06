package kr.co.direa.errorbook.scanner;

import kr.co.direa.errorbook.annotation.ErrorCode;
import kr.co.direa.errorbook.model.ErrorCodeEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.TypeFilter;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 클래스패스에서 에러코드 enum을 스캔한다.
 *
 * 인식 휴리스틱(전부 OR 조건):
 *  - 클래스명에 Code, Error, Exception 포함
 *  - 패키지 경로에 .exception. / .error. / .errorcode. 포함
 *  - @ErrorCode 애노테이션 마킹
 *
 * getter 추출:
 *  - String 반환 + 이름에 code/cd 포함 → code getter
 *  - String 반환 + 이름에 message/msg/desc 포함 → message getter
 *  - int/Integer 반환 + 이름에 status/httpStatus 포함 → statusCode getter
 *
 * code getter를 못 찾으면 해당 enum은 건너뛴다 (에러코드가 아닐 가능성이 높음).
 */
public class EnumErrorCodeScanner {

    private static final Logger log = LoggerFactory.getLogger(EnumErrorCodeScanner.class);

    public List<ErrorCodeEntry> scan(List<String> packages) {
        ClassPathScanningCandidateComponentProvider provider = new ClassPathScanningCandidateComponentProvider(false) {
            @Override
            protected boolean isCandidateComponent(AnnotatedBeanDefinition beanDefinition) {
                // 기본 체크(concrete, non-abstract)를 우회 — enum은 컴파일 결과에 따라 abstract로 표시될 수 있음
                return true;
            }
        };
        provider.addIncludeFilter(includeFilter());

        Set<String> seen = new HashSet<>();
        List<ErrorCodeEntry> result = new ArrayList<>();
        for (String pkg : packages) {
            if (pkg == null || pkg.isBlank()) continue;
            Set<BeanDefinition> beans = provider.findCandidateComponents(pkg);
            for (BeanDefinition bd : beans) {
                String className = bd.getBeanClassName();
                if (className == null || !seen.add(className)) continue;
                try {
                    Class<?> cls = Class.forName(className, false, Thread.currentThread().getContextClassLoader());
                    if (!cls.isEnum()) continue;
                    extractFromEnum(cls, result);
                } catch (Throwable t) {
                    log.debug("ErrorBook: 클래스 로드 실패 {} ({})", className, t.getMessage());
                }
            }
        }
        return result;
    }

    private TypeFilter includeFilter() {
        return (reader, factory) -> {
            var cls = reader.getClassMetadata();
            if (cls.isInterface()) return false;
            String fqcn = cls.getClassName();
            String simple = fqcn.substring(fqcn.lastIndexOf('.') + 1);

            if (simple.contains("Code") || simple.contains("Error") || simple.contains("Exception")) return true;
            if (reader.getAnnotationMetadata().hasAnnotation(ErrorCode.class.getName())) return true;
            return fqcn.contains(".exception.") || fqcn.contains(".error.") || fqcn.contains(".errorcode.");
        };
    }

    private void extractFromEnum(Class<?> enumCls, List<ErrorCodeEntry> result) {
        Object[] constants = enumCls.getEnumConstants();
        if (constants == null || constants.length == 0) return;

        ResolvedGetters getters = resolveGetters(enumCls);
        if (getters.codeGetter() == null) {
            // 코드 getter를 못 찾으면 일반 enum일 가능성이 높음 → 스킵
            return;
        }

        ErrorCode classAnno = enumCls.getAnnotation(ErrorCode.class);
        String classCategory = classAnno != null && !classAnno.category().isEmpty() ? classAnno.category() : null;
        String classSeverity = classAnno != null && !classAnno.severity().isEmpty() ? classAnno.severity() : null;
        String simpleName = enumCls.getSimpleName();

        for (Object c : constants) {
            try {
                ErrorCodeEntry entry = new ErrorCodeEntry();
                entry.setSourceClass(enumCls.getName());
                entry.setSourceClassShort(simpleName);
                entry.setSourceMember(((Enum<?>) c).name());

                Object codeVal = getters.codeGetter().invoke(c);
                entry.setCode(codeVal != null ? codeVal.toString() : ((Enum<?>) c).name());

                if (getters.messageGetter() != null) {
                    Object msgVal = getters.messageGetter().invoke(c);
                    if (msgVal != null) entry.setMessage(msgVal.toString());
                }
                if (getters.statusGetter() != null) {
                    Object statusVal = getters.statusGetter().invoke(c);
                    if (statusVal instanceof Number n) entry.setStatusCode(n.intValue());
                }

                ErrorCode fieldAnno = null;
                try {
                    var field = enumCls.getField(((Enum<?>) c).name());
                    fieldAnno = field.getAnnotation(ErrorCode.class);
                } catch (NoSuchFieldException ignored) {
                }

                if (fieldAnno != null) {
                    if (!fieldAnno.category().isEmpty()) entry.setCategory(fieldAnno.category());
                    if (!fieldAnno.severity().isEmpty()) entry.setSeverity(fieldAnno.severity());
                    if (!fieldAnno.cause().isEmpty()) entry.setCause(fieldAnno.cause());
                    if (!fieldAnno.solution().isEmpty()) entry.setSolution(fieldAnno.solution());
                }
                if (entry.getCategory() == null && classCategory != null) entry.setCategory(classCategory);
                if (entry.getSeverity() == null && classSeverity != null) entry.setSeverity(classSeverity);

                result.add(entry);
            } catch (Throwable t) {
                log.debug("ErrorBook: enum 값 추출 실패 {}.{}: {}", enumCls.getName(), c, t.getMessage());
            }
        }
    }

    private ResolvedGetters resolveGetters(Class<?> enumCls) {
        Method codeM = null, msgM = null, statusM = null;

        for (Method m : enumCls.getMethods()) {
            if (m.getParameterCount() != 0) continue;
            if (Modifier.isStatic(m.getModifiers())) continue;
            // Object/Enum 메소드 제외 — hashCode가 "code"에 매치되는 사고 방지
            Class<?> decl = m.getDeclaringClass();
            if (decl == Object.class || decl == Enum.class) continue;

            String n = m.getName().toLowerCase().replace("_", "");
            Class<?> ret = m.getReturnType();

            if (ret == String.class) {
                boolean codeMatch = n.contains("code") || n.endsWith("cd");
                boolean msgMatch = n.contains("message") || n.contains("msg") || n.contains("desc");
                if (msgM == null && msgMatch) msgM = m;
                else if (codeM == null && codeMatch) codeM = m;
            } else if (ret == int.class || ret == Integer.class) {
                boolean statusMatch = n.contains("status") || n.contains("httpstatus");
                if (statusM == null && statusMatch) statusM = m;
            }
        }
        return new ResolvedGetters(codeM, msgM, statusM);
    }

    private record ResolvedGetters(Method codeGetter, Method messageGetter, Method statusGetter) {
    }
}
