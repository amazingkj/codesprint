package kr.co.direa.fallbackserver.exception.code;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ResponseCode {
    INTERNAL_ERROR(200,"FALLBACK-ERR-5000","INTERNAL_SERVER_ERROR"),
    FALLBACK_ID_IS_NULL(200, "FALLBACK-ERR-5001","FALLBACK_ID가 존재하지 않습니다."),
    MESSAGE_IS_NULL(200, "FALLBACK-ERR-5002","Fallback 대응 메시지 없음."),


    CACHE_ERROR_DELETING(200, "FALLBACK-ERR-50070","Cache All Del 오류 : Cache 정보 전체 삭제중 오류입니다."),
    CACHE_UNABLE_TO_SAVE_DATA(200, "FALLBACK-ERR-50071","Cache Put 오류 : 해당 Cache에 데이터를 저장할 수 없습니다."),
    CACHE_KEY_DOES_NOT_EXIST(200, "FALLBACK-ERR-50072","key가 해당 캐쉬에 존재하지 않습니다."),
    CACHE_COULD_NOT_GET_CACHE(200, "FALLBACK-ERR-50073", "Cache 조회 오류 : 해당 Cache를 가져올 수 없습니다. Cache 및 CacheManager 정보를 확인해 주십시오."),


    ;

    private int statusCode;
    private String errorCode;
    private String message;
}
