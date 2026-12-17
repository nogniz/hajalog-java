package hajalog.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import hajalog.model.*;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 하자 기록을 폴더에 저장하고 불러온다.
 *
 * hajalog-data/
 *  ├─ records/   기록 1건 = JSON 파일 1개 ({id}.json)
 *  └─ photos/    기록별 사진 폴더 ({id}/01.jpg ...)
 *
 * 사진은 원래 위치와 상관없이 기록 폴더로 복사해서, 원본을 지우거나 옮겨도 기록이 깨지지 않게 한다.
 * 기록 파일 안의 사진 경로는 hajalog-data 기준 상대 경로로 저장한다.
 */
public class RecordRepository implements Repository<DefectRecord, String> {

    private final Path baseDir;
    private final Path recordsDir;
    private final Path photosDir;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    /** 메모리에 올려 둔 기록 (id → 기록). 화면은 여기서 읽는다. */
    private final Map<String, DefectRecord> cache = new LinkedHashMap<>();
    /** 마지막 loadAll()에서 읽지 못한 파일과 이유 */
    private final List<String> loadErrors = new ArrayList<>();

    public RecordRepository(Path baseDir) throws IOException {
        this.baseDir = baseDir.toAbsolutePath();
        this.recordsDir = this.baseDir.resolve("records");
        this.photosDir = this.baseDir.resolve("photos");
        Files.createDirectories(recordsDir);
        Files.createDirectories(photosDir);
    }

    // ------------------------------------------------------------------
    // 저장·불러오기
    // ------------------------------------------------------------------

    /** records 폴더의 JSON을 모두 읽어 메모리에 올린다. 깨진 파일은 건너뛰고 getLoadErrors()에 남긴다. */
    public void loadAll() throws IOException {
        cache.clear();
        loadErrors.clear();
        try (Stream<Path> files = Files.list(recordsDir)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    RecordData data = gson.fromJson(reader, RecordData.class);
                    DefectRecord record = RecordMapper.fromData(data);
                    cache.put(record.getId(), record);
                } catch (JsonParseException | IllegalArgumentException | NullPointerException e) {
                    loadErrors.add(file.getFileName() + ": " + e.getMessage());
                }
            }
        }
    }

    /** 기록 하나를 파일에 쓴다. 쓰는 도중 실패해도 기존 파일이 깨지지 않게 임시 파일에 쓴 뒤 바꿔치기한다. */
    @Override
    public void save(DefectRecord record) throws IOException {
        Path target = recordFile(record.getId());
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");
        try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            gson.toJson(RecordMapper.toData(record), writer);
        }
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
        cache.put(record.getId(), record);
    }

    @Override
    public Optional<DefectRecord> findById(String id) {
        return Optional.ofNullable(cache.get(id));
    }

    /** 전체 기록, 발견일이 최근인 순 */
    @Override
    public List<DefectRecord> findAll() {
        return cache.values().stream()
                .sorted(byFoundDateDesc())
                .toList();
    }

    /** 기록 파일과 사진 폴더를 함께 지운다 */
    @Override
    public void delete(String id) throws IOException {
        Files.deleteIfExists(recordFile(id));
        Path dir = photosDir.resolve(id);
        if (Files.exists(dir)) {
            try (Stream<Path> walk = Files.walk(dir)) {
                for (Path p : walk.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(p);
                }
            }
        }
        cache.remove(id);
    }

    // ------------------------------------------------------------------
    // 사진
    // ------------------------------------------------------------------

    /**
     * 사진 파일을 기록 폴더로 복사하고 촬영 항목에 붙인다.
     * 파일 이름은 촬영 항목 순서대로 01, 02 ... (확장자는 원본을 따른다)
     */
    public void importPhoto(DefectRecord record, String photoItem, Path source)
            throws IOException, InvalidInputException {
        checkImage(source);
        int index = record.getDefect().getRequiredPhotos().indexOf(photoItem);
        if (index < 0) throw new InvalidInputException("없는 촬영 항목이에요: " + photoItem);

        String fileName = String.format("%02d%s", index + 1, extensionOf(source));
        String relative = copyIntoRecordFolder(record.getId(), source, fileName);
        record.attachPhoto(photoItem, relative);
    }

    /** 후속 기록 사진을 기록 폴더로 복사한다 (f-날짜-번호.jpg) */
    public void importFollowUpPhoto(DefectRecord record, FollowUp followUp, Path source)
            throws IOException, InvalidInputException {
        checkImage(source);
        String fileName = "f-" + followUp.getDate() + "-" + (followUp.getPhotoPaths().size() + 1) + extensionOf(source);
        followUp.addPhoto(copyIntoRecordFolder(record.getId(), source, fileName));
    }

    /** 저장된 상대 경로를 실제 파일 경로로 바꾼다 (화면에 사진을 띄울 때 사용) */
    public Path resolvePhoto(String relativePath) {
        return baseDir.resolve(relativePath);
    }

    private String copyIntoRecordFolder(String recordId, Path source, String fileName) throws IOException {
        Path dir = photosDir.resolve(recordId);
        Files.createDirectories(dir);
        Files.copy(source, dir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        return "photos/" + recordId + "/" + fileName;
    }

    private static void checkImage(Path source) throws InvalidInputException {
        if (source == null || !Files.isRegularFile(source)) {
            throw new InvalidInputException("사진 파일을 찾을 수 없어요.");
        }
        String ext = extensionOf(source);
        if (!List.of(".jpg", ".jpeg", ".png").contains(ext)) {
            throw new InvalidInputException("jpg, png 사진만 첨부할 수 있어요.");
        }
    }

    private static String extensionOf(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot).toLowerCase();
    }

    // ------------------------------------------------------------------
    // 검색·정렬·집계 (람다·스트림)
    // ------------------------------------------------------------------

    public List<DefectRecord> findByStatus(Status status) {
        return filter(r -> r.getStatus() == status);
    }

    public List<DefectRecord> findByType(DefectType type) {
        return filter(r -> r.getDefect().getType() == type);
    }

    /** 아직 끝나지 않은 기록 (수리 완료가 아닌 것) */
    public List<DefectRecord> findOpen() {
        return filter(r -> r.getStatus() != Status.DONE);
    }

    /** 위치·항목·메모에 검색어가 들어간 기록 */
    public List<DefectRecord> search(String keyword) {
        if (keyword == null || keyword.isBlank()) return findAll();
        String k = keyword.trim();
        return filter(r -> r.getDefect().getSubject().contains(k)
                || r.getDefect().getType().getLabel().contains(k)
                || r.getMemo().contains(k));
    }

    /** 원하는 조건으로 거른다. 결과는 발견일이 최근인 순 */
    public List<DefectRecord> filter(java.util.function.Predicate<DefectRecord> condition) {
        return cache.values().stream()
                .filter(condition)
                .sorted(byFoundDateDesc())
                .toList();
    }

    /** 유형별 기록 수 (EnumMap이라 유형 순서대로 나온다) */
    public Map<DefectType, Long> countByType() {
        return cache.values().stream()
                .collect(Collectors.groupingBy(r -> r.getDefect().getType(),
                        () -> new EnumMap<>(DefectType.class), Collectors.counting()));
    }

    /** 상태별 기록 수 */
    public Map<Status, Long> countByStatus() {
        return cache.values().stream()
                .collect(Collectors.groupingBy(DefectRecord::getStatus,
                        () -> new EnumMap<>(Status.class), Collectors.counting()));
    }

    private static Comparator<DefectRecord> byFoundDateDesc() {
        return Comparator.comparing((DefectRecord r) -> r.getDefect().getFoundDate(),
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(DefectRecord::getId);
    }

    // ------------------------------------------------------------------

    private Path recordFile(String id) {
        return recordsDir.resolve(id + ".json");
    }

    public List<String> getLoadErrors() { return List.copyOf(loadErrors); }

    public Path getBaseDir() { return baseDir; }
}
