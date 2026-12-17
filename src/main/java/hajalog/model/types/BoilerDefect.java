package hajalog.model.types;

import hajalog.model.*;

import java.util.List;

import static hajalog.model.Option.of;

/** 보일러·온수 */
public class BoilerDefect extends Defect {

    @Override public DefectType getType() { return DefectType.BOILER; }

    @Override public String getItemLabel() { return "무엇이 안 되나요?"; }

    @Override protected String getItemLabelShort() { return "문제"; }

    @Override
    public List<Option> getItems() {
        return List.of(of("hot_water", "온수"), of("heating", "난방"), of("both", "온수·난방 둘 다"),
                of("controller", "온도 조절기"), of("boiler", "보일러 본체"));
    }

    @Override public String getSymptomLabel() { return "어떤 상태인가요?"; }

    @Override
    public List<Option> getSymptoms() {
        return List.of(of("none", "아예 안 나옴·안 됨"), of("lukewarm", "미지근함"), of("some_rooms", "일부 방만 차가움"),
                of("error", "에러 표시"), of("noise", "소음"), of("leak", "물이 샘"));
    }

    @Override
    public List<String> getRequiredPhotos() {
        return List.of("보일러나 온도 조절기 화면", "보일러 모델명 스티커");
    }

    @Override
    public List<Question> getQuestions() {
        // 증상에 "에러 표시"를 골랐을 때만 묻는다
        return List.of(
                Question.text("error_code", "에러 코드 (화면에 보이는 그대로)", "에러 코드")
                        .showIf(a -> a.has(SYMPTOMS_Q, "error")));
    }

    @Override
    protected List<Tip> getTips() {
        return List.of(
                Tip.always("가스 냄새가 나면 보일러를 쓰지 말고 환기한 뒤 바로 관리인·가스 공급사에 알려 주세요."),
                Tip.always("에러 코드와 모델명을 찍어 두면 수리 접수가 빨라질 수 있어요."),
                Tip.always("보일러 덮개를 열거나 직접 고치지 마세요."),
                Tip.when(a -> a.has(SYMPTOMS_Q, "leak"),
                        "보일러 아래로 물이 새면 수건을 깔고, 콘센트 쪽으로 물이 가지 않게 해 주세요."));
    }

    @Override public String getIssuePhrase() { return "고장이 나서"; }

    @Override
    public List<String> getDefaultRequests() {
        return List.of("보일러 점검·수리", "방문 가능한 일정 안내");
    }
}
