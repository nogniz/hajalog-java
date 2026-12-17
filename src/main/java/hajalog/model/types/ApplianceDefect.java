package hajalog.model.types;

import hajalog.model.*;

import java.util.List;

import static hajalog.model.Option.of;

/** 옵션 가전 (에어컨, 냉장고, 세탁기 등) */
public class ApplianceDefect extends Defect {

    @Override public DefectType getType() { return DefectType.APPLIANCE; }

    @Override public String getItemLabel() { return "어떤 가전인가요?"; }

    @Override protected String getItemLabelShort() { return "가전"; }

    @Override
    public List<Option> getItems() {
        return List.of(of("aircon", "에어컨"), of("fridge", "냉장고"), of("washer", "세탁기"),
                of("microwave", "전자레인지"), of("stove", "인덕션·가스레인지"), of("hood", "주방 후드"),
                of("other_app", "그 밖의 가전"));
    }

    @Override public String getSymptomLabel() { return "어떤 상태인가요?"; }

    @Override
    public List<Option> getSymptoms() {
        return List.of(of("no_power", "전원이 안 켜짐"), of("weak", "성능이 약함"), of("noise", "이상한 소리"),
                of("leak", "물이 샘"), of("smell", "냄새"), of("error", "에러 표시"), of("dirty", "오염·얼룩"));
    }

    /** 가전은 "지금 쓸 수 있나요?"를 묻는다 */
    @Override public boolean asksUsable() { return true; }

    @Override
    public List<String> getRequiredPhotos() {
        return List.of("가전 전체", "에러 표시나 모델명 스티커");
    }

    @Override
    public List<Question> getQuestions() {
        return List.of(Question.text("model", "모델명이나 에러 표시 (선택)", "모델명·에러"));
    }

    @Override
    protected List<Tip> getTips() {
        return List.of(
                Tip.always("모델명과 에러 표시를 찍어 두면 A/S 접수가 빨라질 수 있어요."),
                Tip.always("덮개를 열거나 직접 분해하지 마세요."),
                Tip.when(a -> a.has(ITEM_Q, "fridge"), "냉장고가 안 되면 상하기 쉬운 음식부터 옮겨 두세요."),
                Tip.when(a -> a.has(SYMPTOMS_Q, "leak"), "물이 새면 아래에 수건을 깔고, 콘센트 쪽으로 물이 가지 않게 해 주세요."),
                Tip.when(a -> a.has(SYMPTOMS_Q, "dirty"), "입주 때부터 오염돼 있었다면 그 점을 메모에 꼭 남겨 두세요."));
    }

    @Override public String getIssuePhrase() { return "고장이 나서"; }

    @Override
    public List<String> getDefaultRequests() {
        return List.of("수리 접수 또는 A/S 기사 방문", "방문 가능한 일정 안내");
    }
}
