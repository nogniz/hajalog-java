package hajalog.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 모든 하자의 공통 부분.
 *
 * 화면과 메시지 생성 코드는 이 클래스만 보고 동작한다.
 * 유형마다 다른 내용(무엇을 찍을지, 무엇을 물을지, 어떻게 대응할지)은
 * 하위 클래스가 추상 메서드를 구현해서 정한다. → 새 유형은 하위 클래스 하나만 추가하면 된다.
 */
public abstract class Defect {

    /** 모든 유형에 공통인 질문 ID */
    public static final String ITEM_Q = "item";
    public static final String SYMPTOMS_Q = "symptoms";
    public static final String USABLE_Q = "usable";

    /** "지금 쓸 수 있나요?" 선택지 */
    public static final List<Option> USABLE_OPTIONS = List.of(
            Option.of("ok", "쓸 수 있어요"),
            Option.of("partly", "불편하지만 써요"),
            Option.of("no", "못 써요"));

    private Place place;
    private LocalDate foundDate;
    private final Answers answers = new Answers();

    protected Defect() {
        this.foundDate = LocalDate.now();
    }

    // ------------------------------------------------------------------
    // 유형마다 다른 내용 (하위 클래스가 구현)
    // ------------------------------------------------------------------

    public abstract DefectType getType();

    /** "무엇이" 질문 문구 (예: "어디에 생겼나요?") */
    public abstract String getItemLabel();

    public abstract List<Option> getItems();

    /** 상태 질문 문구 (예: "어떤 모습인가요?") */
    public abstract String getSymptomLabel();

    public abstract List<Option> getSymptoms();

    /** 촬영 가이드: 찍어야 할 사진 목록 */
    public abstract List<String> getRequiredPhotos();

    /** 유형별 추가 질문 */
    public abstract List<Question> getQuestions();

    /** 대응 안내 후보 전체. 실제로 보여 줄 것은 getGuide()가 답변을 보고 고른다. */
    protected abstract List<Tip> getTips();

    /** 메시지의 "{위치 항목}에 ___ 연락드려요"에 들어갈 말 (예: "물이 새서") */
    public abstract String getIssuePhrase();

    /** 집주인에게 부탁할 내용 기본값 */
    public abstract List<String> getDefaultRequests();

    /** "지금 쓸 수 있나요?"를 물을지. 기본은 묻지 않는다. */
    public boolean asksUsable() {
        return false;
    }

    /** 메시지의 "위치 + 항목"에 항목 이름을 넣을지 (벌레 종류처럼 장소가 아니면 false) */
    protected boolean itemInSubject() {
        return true;
    }

    // ------------------------------------------------------------------
    // 공통 동작
    // ------------------------------------------------------------------

    /** 지금 답변 기준으로 보여 줄 대응 안내 */
    public List<String> getGuide() {
        return getTips().stream()
                .filter(tip -> tip.appliesTo(answers))
                .map(Tip::text)
                .toList();
    }

    /** 지금 답변 기준으로 화면에 보여 줄 추가 질문 */
    public List<Question> getVisibleQuestions() {
        return getQuestions().stream()
                .filter(q -> q.isVisible(answers))
                .toList();
    }

    /** 고른 항목의 이름 (예: "천장"). 고르지 않았으면 null */
    public String getItemName() {
        String value = answers.first(ITEM_Q);
        return getItems().stream()
                .filter(o -> o.value().equals(value))
                .map(Option::label)
                .findFirst()
                .orElse(null);
    }

    /** 고른 상태 이름 목록 (예: ["물이 떨어짐", "점점 번짐"]) */
    public List<String> getSymptomNames() {
        List<String> chosen = answers.get(SYMPTOMS_Q);
        return getSymptoms().stream()
                .filter(o -> chosen.contains(o.value()))
                .map(Option::label)
                .toList();
    }

    /** 메시지에 쓰는 "위치 + 항목" (예: "욕실 천장") */
    public String getSubject() {
        List<String> parts = new ArrayList<>();
        if (place != null) parts.add(place.getLabel());
        if (itemInSubject() && getItemName() != null) parts.add(getItemName());
        return parts.isEmpty() ? getType().getLabel() : String.join(" ", parts);
    }

    /** "지금 쓸 수 있나요?" 답의 문장. 묻지 않았거나 답이 없으면 null */
    public String getUsableSentence() {
        if (!asksUsable()) return null;
        String value = answers.first(USABLE_Q);
        if (value == null) return null;
        return switch (value) {
            case "ok" -> "사용은 할 수 있어요.";
            case "partly" -> "불편하지만 사용은 하고 있어요.";
            case "no" -> "지금은 사용할 수 없는 상태예요.";
            default -> null;
        };
    }

    /** 메시지·보고서의 [내용] 목록 (예: "생긴 곳: 천장") */
    public List<String> getFacts() {
        List<String> facts = new ArrayList<>();
        if (getItemName() != null) facts.add(getItemLabelShort() + ": " + getItemName());
        if (!getSymptomNames().isEmpty()) facts.add("상태: " + String.join(", ", getSymptomNames()));
        for (Question q : getVisibleQuestions()) {
            if (q.getFactLabel() == null || !answers.isAnswered(q.getId())) continue;
            List<String> labels = answers.get(q.getId()).stream().map(q::labelOf).toList();
            facts.add(q.getFactLabel() + ": " + String.join(", ", labels));
        }
        facts.add("발견일: " + foundDate);
        return facts;
    }

    /** [내용] 목록에서 항목을 부르는 이름. 필요하면 하위 클래스가 바꾼다. */
    protected String getItemLabelShort() {
        return "부위";
    }

    /**
     * 입력 검사. 문제가 있으면 InvalidInputException을 던진다.
     * 사진 개수 검사는 DefectRecord가 한다.
     */
    public void validate() throws InvalidInputException {
        if (place == null) throw new InvalidInputException("장소를 골라 주세요.");
        if (!answers.isAnswered(ITEM_Q)) throw new InvalidInputException("'" + getItemLabel() + "'에 답해 주세요.");
        if (!answers.isAnswered(SYMPTOMS_Q)) throw new InvalidInputException("상태를 하나 이상 골라 주세요.");
        if (foundDate == null) throw new InvalidInputException("발견한 날짜를 입력해 주세요.");
        if (foundDate.isAfter(LocalDate.now())) throw new InvalidInputException("발견한 날짜가 오늘보다 늦을 수 없어요.");
    }

    // ------------------------------------------------------------------
    // getter / setter
    // ------------------------------------------------------------------

    public Place getPlace() { return place; }
    public void setPlace(Place place) { this.place = place; }

    public LocalDate getFoundDate() { return foundDate; }
    public void setFoundDate(LocalDate foundDate) { this.foundDate = foundDate; }

    public Answers getAnswers() { return answers; }

    @Override
    public String toString() {
        return "[" + getType().getLabel() + "] " + getSubject() + " (" + foundDate + ")";
    }
}
