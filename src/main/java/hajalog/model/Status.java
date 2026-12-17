package hajalog.model;

/** 하자 기록의 진행 상태 */
public enum Status {
    RECORDED("기록함"),
    REPORTED("집주인에게 알림"),
    DONE("수리 완료"),
    RECURRED("재발");

    private final String label;

    Status(String label) { this.label = label; }

    public String getLabel() { return label; }
}
