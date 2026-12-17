package hajalog.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** 하자 기록에 이어 붙이는 후속 기록 (변화·전달·수리 완료·재발) */
public class FollowUp {

    private final LocalDate date;
    private final FollowUpKind kind;
    private final String memo;
    private final List<String> photoPaths = new ArrayList<>();

    public FollowUp(LocalDate date, FollowUpKind kind, String memo) {
        this.date = date;
        this.kind = kind;
        this.memo = memo == null ? "" : memo.trim();
    }

    public void addPhoto(String path) { photoPaths.add(path); }

    public LocalDate getDate() { return date; }
    public FollowUpKind getKind() { return kind; }
    public String getMemo() { return memo; }
    public List<String> getPhotoPaths() { return List.copyOf(photoPaths); }

    @Override
    public String toString() {
        return date + " [" + kind.getLabel() + "] " + memo;
    }
}
