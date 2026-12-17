package hajalog.model;

/** 선택지 하나. value는 저장용 ID, label은 화면에 보이는 글자 */
public record Option(String value, String label) {

    public static Option of(String value, String label) {
        return new Option(value, label);
    }
}
