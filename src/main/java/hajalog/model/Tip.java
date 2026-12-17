package hajalog.model;

import java.util.function.Predicate;

/** 대응 안내 문구 하나. when이 null이면 항상, 아니면 답변이 조건을 만족할 때만 보여 준다. */
public record Tip(String text, Predicate<Answers> when) {

    public static Tip always(String text) {
        return new Tip(text, null);
    }

    public static Tip when(Predicate<Answers> condition, String text) {
        return new Tip(text, condition);
    }

    public boolean appliesTo(Answers answers) {
        return when == null || when.test(answers);
    }
}
