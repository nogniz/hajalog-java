package hajalog.model.types;

import hajalog.model.*;

import java.util.List;

import static hajalog.model.Option.of;

/** 누수 */
public class LeakDefect extends Defect {

    @Override public DefectType getType() { return DefectType.LEAK; }

    @Override public String getItemLabel() { return "어디서 물이 새나요?"; }

    @Override protected String getItemLabelShort() { return "새는 곳"; }

    @Override
    public List<Option> getItems() {
        return List.of(of("ceiling", "천장"), of("wall", "벽"), of("floor", "바닥"),
                of("window", "창문·창틀"), of("pipe", "배관·보일러 주변"));
    }

    @Override public String getSymptomLabel() { return "어떤 상태인가요?"; }

    @Override
    public List<Option> getSymptoms() {
        return List.of(of("dripping", "물이 떨어짐"), of("stain", "젖은 자국·얼룩"),
                of("wet", "벽지·장판이 젖음"), of("spreading", "점점 번짐"),
                of("rain", "비 올 때 심해짐"), of("mold", "곰팡이도 생김"));
    }

    @Override
    public List<String> getRequiredPhotos() {
        return List.of("물이 샌 자리 전체", "가까이 (물방울·얼룩)", "바로 위나 주변");
    }

    @Override
    public List<Question> getQuestions() {
        return List.of(
                Question.single("source", "물이 어디서 오는 것 같나요?", "추정 원인", true,
                        of("upstairs", "윗집"), of("outside", "외벽·창문"), of("pipe", "배관")),
                Question.single("electric", "전등·콘센트 근처인가요?", "전기 설비 근처", false,
                        of("yes", "예"), of("no", "아니오")));
    }

    @Override
    protected List<Tip> getTips() {
        return List.of(
                Tip.when(a -> a.has("electric", "yes"),
                        "전등·콘센트 근처라면 해당 구역 차단기를 내리고 그 주변 전기 제품은 쓰지 마세요."),
                Tip.always("떨어지는 물은 그릇이나 수건으로 받아 두고, 물건은 젖지 않는 곳으로 옮겨 두세요."),
                Tip.when(a -> a.hasAny("source", "upstairs", Answers.UNKNOWN),
                        "윗집에서 오는 물일 수 있어요. 집주인과 함께 관리실에도 알려 주세요."),
                Tip.always("같은 자리를 며칠 간격으로 찍어 두면 번지는 과정을 보여 줄 수 있어요."),
                Tip.always("천장이나 벽지를 직접 뜯지 마세요."));
    }

    @Override public String getIssuePhrase() { return "물이 새서"; }

    @Override
    public List<String> getDefaultRequests() {
        return List.of("누수 원인 확인과 수리", "젖은 부위 보수", "방문 가능한 일정 안내");
    }
}
