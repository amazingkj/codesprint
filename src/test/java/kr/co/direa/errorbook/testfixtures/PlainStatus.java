package kr.co.direa.errorbook.testfixtures;

/**
 * 이름·패키지·애노테이션 어느 것에도 걸리지 않으므로 스캐너가 후보로조차 잡지 않아야 한다.
 * (필터에서 빠져 후보 목록에 들어가지 않음)
 */
public enum PlainStatus {
    UP, DOWN
}
