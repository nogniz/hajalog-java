package hajalog.model.types;

import hajalog.model.*;

import java.util.List;

import static hajalog.model.Option.of;

/** 벌레 */
public class PestDefect extends Defect {

    @Override public DefectType getType() { return DefectType.PEST; }

    @Override public String getItemLabel() { return "어떤 벌레인가요?"; }

    @Override protected String getItemLabelShort() { return "벌레"; }

    /** 벌레 종류는 장소가 아니므로 "위치 + 항목"에 넣지 않는다 */
    @Override protected boolean itemInSubject() { return false; }

    @Override
    public List<Option> getItems() {
        return List.of(of("cockroach", "바퀴벌레"), of("ant", "개미"), of("fly", "날벌레·초파리"),
                of("mosquito", "모기"), of("silverfish", "좀벌레"), of("unknown_bug", "모르는 벌레"));
    }

    @Override public String getSymptomLabel() { return "얼마나 자주 보이나요?"; }

    @Override
    public List<Option> getSymptoms() {
        return List.of(of("sometimes", "가끔 보임"), of("daily", "매일 보임"), of("many", "여러 마리"),
                of("traces", "알·배설물 흔적"));
    }

    @Override
    public List<String> getRequiredPhotos() {
        return List.of("벌레가 보인 자리", "벌레가 나오는 것 같은 틈·배수구");
    }

    @Override
    public List<Question> getQuestions() {
        return List.of(Question.multi("from", "어디서 나오는 것 같나요?", "나오는 곳", true,
                of("drain", "배수구"), of("sink_under", "싱크대 아래"), of("window", "창문·방충망"),
                of("gap", "벽 틈·콘센트"), of("door", "현관문 틈")));
    }

    @Override
    protected List<Tip> getTips() {
        return List.of(
                Tip.always("언제·어디서 봤는지 계속 기록해 두면 방역을 요청할 때 도움이 돼요."),
                Tip.when(a -> a.hasAny("from", "drain", "sink_under", Answers.UNKNOWN),
                        "배수구는 쓰지 않을 때 마개를 덮어 두면 도움이 될 수 있어요."),
                Tip.when(a -> a.has("from", "window"), "방충망에 구멍이 있다면 그 부분도 사진으로 남겨 두세요."),
                Tip.always("음식물은 밀폐해서 보관하고 바로 치우면 덜 꼬일 수 있어요."));
    }

    /** "바퀴벌레가 자꾸 나와서"처럼 고른 벌레 이름에 맞는 조사를 붙인다 */
    @Override
    public String getIssuePhrase() {
        String name = getItemName() == null ? "벌레" : getItemName();
        return name + josaIGa(name) + " 자꾸 나와서";
    }

    /** 마지막 글자에 받침이 있으면 "이", 없으면 "가" */
    static String josaIGa(String word) {
        char last = word.charAt(word.length() - 1);
        if (last < '가' || last > '힣') return "이(가)";
        return (last - '가') % 28 == 0 ? "가" : "이";
    }

    @Override
    public List<String> getDefaultRequests() {
        return List.of("방역이나 벌레가 들어오는 틈 확인", "처리 일정 안내");
    }
}
