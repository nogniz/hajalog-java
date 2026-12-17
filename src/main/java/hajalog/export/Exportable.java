package hajalog.export;

import hajalog.model.DefectRecord;

/**
 * 하자 기록을 밖으로 내보내는 방법.
 * T는 결과 형식 (메시지는 String, PDF는 저장된 파일 경로).
 */
public interface Exportable<T> {

    T export(DefectRecord record) throws Exception;
}
