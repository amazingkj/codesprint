package kr.co.direa.gateway.exception.code;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ResponseCode {
    INTER_SERVER_ERROR(500,"COMMON-ERR-500","INTER SERVER ERROR"),




    CACHE_ERROR_DELETING(500, "Cruz-Engine-50070","Cache All Del 오류 : Cache 정보 전체 삭제중 오류입니다."),
    CACHE_UNABLE_TO_SAVE_DATA(500, "Cruz-Engine-50071","Cache Put 오류 : 해당 Cache에 데이터를 저장할 수 없습니다."),
    CACHE_KEY_DOES_NOT_EXIST(500, "Cruz-Engine-50072","key가 해당 캐쉬에 존재하지 않습니다."),
    CACHE_COULD_NOT_GET_CACHE(500, "Cruz-Engine-50073", "Cache 조회 오류 : 해당 Cache를 가져올 수 없습니다. Cache 및 CacheManager 정보를 확인해 주십시오."),
    CACHE_UNREGISTERED_API(500, "Cruz-Engine-50074", "Router Info 오류 : 미등록 API 입니다. API 등록 확인 바랍니다."),
    CACHE_URI_MISMATCH(500, "Cruz-Engine-50075", "Router Info 오류 : URI가 불일치 합니다."),
    CACHE_URI_IS_NULL(500, "Cruz-Engine-50076", "Router Info 오류 : URI 값이 없습니다."),
    CACHE_WRONG_RULE_ID(500, "Cruz-Engine-50077", "Router Info 오류 : 전문ID를 정상적으로 생성하지 못했습니다. (해당 채널의 ID생성 규칙이 올바르게 등록되었는지 운영담당자에 문의)"),
    CACHE_RULE_ID_ERROR(500, "Cruz-Engine-50078", "Router Info 오류 : 전문ID생성 오류 (전문종별 및 업무구분코드 중 필드타입과 상이하게 데이터가 들어왔는지 여부 확인 (예) NUMBER TYPE인데 문자가 들어 온 경우"),
    CACHE_UNREGISTERED_RULE_ID(500, "Cruz-Engine-50079", "Router Info 오류 : 미등록전문입니다. 전문등록 확인 바랍니다."),




            ;

    private int statusCode;
    private String errorCode;
    private String message;
}