package hajalog.model;

import java.util.List;
import java.util.function.Predicate;

/**
 * 유형별 추가 질문.
 * showIf가 있으면 그 조건을 만족할 때만 화면에 보인다 (예: 증상에 "에러 표시"를 고른 경우).
 */
public class Question {

    private final String id;
    private final String label;
    private final QuestionType type;
    private final List<Option> options;
    private final boolean allowUnknown;
    private final String factLabel;          // 메시지·보고서의 [내용] 목록에서 쓰는 이름
    private final Predicate<Answers> showIf; // null이면 항상 보임

    public Question(String id, String label, QuestionType type, List<Option> options,
                    boolean allowUnknown, String factLabel, Predicate<Answers> showIf) {
        this.id = id;
        this.label = label;
        this.type = type;
        this.options = options == null ? List.of() : List.copyOf(options);
        this.allowUnknown = allowUnknown;
        this.factLabel = factLabel;
        this.showIf = showIf;
    }

    public static Question single(String id, String label, String factLabel, boolean allowUnknown, Option... options) {
        return new Question(id, label, QuestionType.SINGLE, List.of(options), allowUnknown, factLabel, null);
    }

    public static Question multi(String id, String label, String factLabel, boolean allowUnknown, Option... options) {
        return new Question(id, label, QuestionType.MULTI, List.of(options), allowUnknown, factLabel, null);
    }

    public static Question text(String id, String label, String factLabel) {
        return new Question(id, label, QuestionType.SHORT_TEXT, null, false, factLabel, null);
    }

    /** 같은 질문에 표시 조건만 붙인 새 질문을 돌려준다 */
    public Question showIf(Predicate<Answers> condition) {
        return new Question(id, label, type, options, allowUnknown, factLabel, condition);
    }

    public boolean isVisible(Answers answers) {
        return showIf == null || showIf.test(answers);
    }

    /** 저장값을 화면 글자로 바꾼다 (예: "yes" → "닦아도 다시 생겨요") */
    public String labelOf(String value) {
        if (Answers.UNKNOWN.equals(value)) return "모름";
        return options.stream()
                .filter(o -> o.value().equals(value))
                .map(Option::label)
                .findFirst()
                .orElse(value); // 짧게 입력한 답은 그대로
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public QuestionType getType() { return type; }
    public List<Option> getOptions() { return options; }
    public boolean isAllowUnknown() { return allowUnknown; }
    public String getFactLabel() { return factLabel; }
}
