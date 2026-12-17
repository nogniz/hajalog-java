package hajalog.storage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON 파일에 그대로 쓰는 모양.
 * Defect는 추상 클래스라서 Gson이 바로 다시 만들 수 없으므로,
 * 유형 이름과 답변만 저장했다가 DefectFactory로 알맞은 하위 클래스를 다시 만든다.
 * 날짜는 "2026-12-17" 같은 문자열로 저장한다.
 */
class RecordData {

    int version = 1; // 저장 형식이 바뀔 때를 대비한 번호

    String id;
    String type;        // DefectType 이름 (예: "LEAK")
    String place;       // Place 이름 (예: "BATHROOM")
    String foundDate;
    String createdDate;
    String status;      // Status 이름
    String memo;
    Map<String, List<String>> answers = new LinkedHashMap<>();
    Map<String, String> photos = new LinkedHashMap<>();
    List<FollowUpData> followUps = new ArrayList<>();

    static class FollowUpData {
        String date;
        String kind;    // FollowUpKind 이름
        String memo;
        List<String> photos = new ArrayList<>();
    }
}
