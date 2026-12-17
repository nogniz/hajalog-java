package hajalog.model;

/** 후속 기록의 종류. 후속 기록을 추가하면 기록의 상태가 nextStatus로 바뀐다. */
public enum FollowUpKind {
    CHANGE("변화", null),               // 상태는 그대로 두고 내용만 남긴다
    SENT("집주인에게 전달", Status.REPORTED),
    REPAIRED("수리 완료", Status.DONE),
    RECURRED("재발", Status.RECURRED);

    private final String label;
    private final Status nextStatus;

    FollowUpKind(String label, Status nextStatus) {
        this.label = label;
        this.nextStatus = nextStatus;
    }

    public String getLabel() { return label; }

    /** 바뀔 상태. 바뀌지 않으면 null */
    public Status getNextStatus() { return nextStatus; }
}
