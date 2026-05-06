package kr.co.direa.errorbook.testfixtures;

/**
 * 클래스명에 "Code" 가 들어있어 이름 휴리스틱은 통과하지만,
 * code getter 라 인식될 만한 메서드가 없으므로 스캐너가 스킵해야 한다.
 */
public enum NotAnErrorCode {
    A, B, C
}
