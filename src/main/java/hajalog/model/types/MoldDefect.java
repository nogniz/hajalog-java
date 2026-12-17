package hajalog.model.types;

import hajalog.model.*;

import java.util.List;

import static hajalog.model.Option.of;

/** 곰팡이·결로 */
public class MoldDefect extends Defect {

    @Override public DefectType getType() { return DefectType.MOLD; }

    @Override public String getItemLabel() { return "어디에 생겼나요?"; }

    @Override protected String getItemLabelShort() { return "생긴 곳"; }

    @Override
    public List<Option> getItems() {
        return List.of(of("wall", "벽·모서리"), of("ceiling", "천장"), of("window", "창문·창틀"),
                of("bathroom", "욕실 벽·천장"), of("closet", "옷장·가구 안"), of("floor", "바닥·장판 밑"));
    }

    @Override public String getSymptomLabel() { return "어떤 모습인가요?"; }

    @Override
    public List<Option> getSymptoms() {
        return List.of(of("black", "검은 곰팡이"), of("spreading", "점점 번짐"), of("drops", "물방울 맺힘"),
                of("smell", "곰팡이 냄새"), of("wallpaper", "벽지 변색·들뜸"), of("belongings", "옷·물건에도 생김"));
    }

    @Override
    public List<String> getRequiredPhotos() {
        return List.of("곰팡이가 생긴 자리 전체", "가까이 (동전을 옆에 두고)");
    }

    @Override
    public List<Question> getQuestions() {
        return List.of(
                Question.single("size", "얼마나 넓은가요?", "범위", false,
                        of("small", "손바닥보다 작아요"), of("medium", "A4 종이 정도"), of("large", "그보다 넓어요")),
                Question.single("recurring", "닦아도 다시 생기나요?", "재발", true,
                        of("yes", "닦아도 다시 생겨요"), of("first", "처음 생겼어요")));
    }

    @Override
    protected List<Tip> getTips() {
        return List.of(
                Tip.always("환기를 자주 하고 제습기를 쓰면 더 번지는 걸 늦출 수 있어요."),
                Tip.always("락스를 다른 세제와 섞어 쓰지 마세요. 유해한 가스가 생길 수 있어요."),
                Tip.always("곰팡이 위에 벽지나 페인트를 덧바르기 전에 집주인에게 먼저 알리는 게 좋아요."),
                Tip.when(a -> a.hasAny("recurring", "yes", Answers.UNKNOWN),
                        "닦아도 다시 생긴다면 단열·결로·누수 확인이 필요할 수 있어요. 같은 자리를 며칠 간격으로 찍어 두세요."));
    }

    @Override public String getIssuePhrase() { return "곰팡이가 생겨서"; }

    @Override
    public List<String> getDefaultRequests() {
        return List.of("곰팡이 원인 확인과 처리", "처리 일정 안내");
    }
}
