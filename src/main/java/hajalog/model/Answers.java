package hajalog.model;

import java.util.*;

/**
 * 질문 ID → 답변 값 목록.
 * 하나 고르기·짧게 입력도 값이 하나인 목록으로 저장해 다루는 방법을 통일한다.
 */
public class Answers {

    /** "모름" 답변의 저장값 */
    public static final String UNKNOWN = "unknown";

    private final Map<String, List<String>> values = new LinkedHashMap<>();

    public void set(String questionId, String... answerValues) {
        set(questionId, Arrays.asList(answerValues));
    }

    public void set(String questionId, List<String> answerValues) {
        List<String> cleaned = answerValues.stream()
                .filter(v -> v != null && !v.isBlank())
                .map(String::trim)
                .toList();
        if (cleaned.isEmpty()) {
            values.remove(questionId);
        } else {
            values.put(questionId, new ArrayList<>(cleaned));
        }
    }

    public List<String> get(String questionId) {
        return values.getOrDefault(questionId, List.of());
    }

    /** 값이 하나인 질문의 답. 없으면 null */
    public String first(String questionId) {
        List<String> list = get(questionId);
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean isAnswered(String questionId) {
        return values.containsKey(questionId);
    }

    /** questionId의 답에 value가 들어 있는지 (팁·질문 표시 조건에 쓴다) */
    public boolean has(String questionId, String value) {
        return get(questionId).contains(value);
    }

    /** questionId의 답에 values 중 하나라도 들어 있는지 */
    public boolean hasAny(String questionId, String... candidates) {
        List<String> list = get(questionId);
        return Arrays.stream(candidates).anyMatch(list::contains);
    }

    public Map<String, List<String>> asMap() {
        return Collections.unmodifiableMap(values);
    }
}
