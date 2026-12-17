package hajalog.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 하자 기록 하나 = 하자 내용(Defect) + 사진 + 메모 + 진행 상태 + 후속 기록.
 * 처음 기록한 뒤에 생기는 변화·수리·재발은 followUps에 시간순으로 이어 붙인다.
 */
public class DefectRecord {

    private static final DateTimeFormatter ID_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final String id;
    private final Defect defect;
    private final LocalDate createdDate;
    private Status status = Status.RECORDED;
    private String memo = "";
    /** 촬영 항목 이름 → 사진 파일 경로 (예: "물이 샌 자리 전체" → "photos/01.jpg") */
    private final Map<String, String> photos = new LinkedHashMap<>();
    private final List<FollowUp> followUps = new ArrayList<>();

    public DefectRecord(Defect defect) {
        this(defect, LocalDate.now());
    }

    public DefectRecord(Defect defect, LocalDate createdDate) {
        this(createdDate.format(ID_DATE) + "-" + defect.getType().name().toLowerCase()
                + "-" + UUID.randomUUID().toString().substring(0, 4), defect, createdDate);
    }

    private DefectRecord(String id, Defect defect, LocalDate createdDate) {
        this.id = Objects.requireNonNull(id);
        this.defect = Objects.requireNonNull(defect);
        this.createdDate = Objects.requireNonNull(createdDate);
    }

    /**
     * 저장 파일에서 읽은 값으로 기록을 다시 만든다.
     * 이미 검사를 통과해 저장된 기록이므로 날짜·사진 검사는 하지 않는다.
     */
    public static DefectRecord restore(String id, Defect defect, LocalDate createdDate, Status status,
                                       String memo, Map<String, String> photos, List<FollowUp> followUps) {
        DefectRecord r = new DefectRecord(id, defect, createdDate);
        r.status = status == null ? Status.RECORDED : status;
        r.setMemo(memo);
        if (photos != null) r.photos.putAll(photos);
        if (followUps != null) {
            r.followUps.addAll(followUps);
            r.followUps.sort(Comparator.comparing(FollowUp::getDate));
        }
        return r;
    }

    /** 촬영 항목에 사진을 붙인다. 없는 항목 이름이면 예외 */
    public void attachPhoto(String photoItem, String path) throws InvalidInputException {
        if (!defect.getRequiredPhotos().contains(photoItem)) {
            throw new InvalidInputException("없는 촬영 항목이에요: " + photoItem);
        }
        photos.put(photoItem, path);
    }

    /** 아직 찍지 않은 촬영 항목 */
    public List<String> getMissingPhotos() {
        return defect.getRequiredPhotos().stream()
                .filter(item -> !photos.containsKey(item))
                .toList();
    }

    /** 저장 전 검사: 하자 내용 + 사진이 최소 1장 있는지 */
    public void validate() throws InvalidInputException {
        defect.validate();
        if (photos.isEmpty()) {
            throw new InvalidInputException("사진을 한 장 이상 첨부해 주세요. (" + defect.getRequiredPhotos().get(0) + ")");
        }
    }

    /** 후속 기록을 추가하고, 종류에 따라 상태를 바꾼다 */
    public void addFollowUp(FollowUp followUp) throws InvalidInputException {
        if (followUp.getDate().isBefore(createdDate)) {
            throw new InvalidInputException("후속 기록 날짜가 처음 기록한 날보다 빠를 수 없어요.");
        }
        if (followUp.getDate().isAfter(LocalDate.now())) {
            throw new InvalidInputException("후속 기록 날짜가 오늘보다 늦을 수 없어요.");
        }
        followUps.add(followUp);
        followUps.sort(Comparator.comparing(FollowUp::getDate));
        Status next = followUp.getKind().getNextStatus();
        if (next != null) status = next;
    }

    /** 가장 최근에 집주인에게 전달한 날짜. 없으면 null */
    public LocalDate getLastSentDate() {
        return followUps.stream()
                .filter(f -> f.getKind() == FollowUpKind.SENT)
                .map(FollowUp::getDate)
                .max(Comparator.naturalOrder())
                .orElse(null);
    }

    /** 첨부 사진 수 (후속 기록 사진 포함) */
    public int getPhotoCount() {
        return photos.size() + followUps.stream().mapToInt(f -> f.getPhotoPaths().size()).sum();
    }

    public String getId() { return id; }
    public Defect getDefect() { return defect; }
    public LocalDate getCreatedDate() { return createdDate; }
    public Status getStatus() { return status; }
    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo == null ? "" : memo.trim(); }
    public Map<String, String> getPhotos() { return Collections.unmodifiableMap(photos); }
    public List<FollowUp> getFollowUps() { return List.copyOf(followUps); }

    @Override
    public String toString() {
        return defect + " · " + status.getLabel();
    }
}
