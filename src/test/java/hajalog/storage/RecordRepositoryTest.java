package hajalog.storage;

import hajalog.TestData;
import hajalog.model.*;
import hajalog.model.types.DefectFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RecordRepositoryTest {

    @TempDir
    Path dir;

    private RecordRepository repo;
    private Path photo;

    @BeforeEach
    void setUp() throws Exception {
        repo = new RecordRepository(dir.resolve("data"));
        photo = TestData.tinyPng(dir, "photo.png");
    }

    private DefectRecord savedLeak() throws Exception {
        DefectRecord r = new DefectRecord(TestData.leak(), LocalDate.now().minusDays(3));
        r.setMemo("샤워 후 심함");
        repo.importPhoto(r, "물이 샌 자리 전체", photo);
        r.addFollowUp(new FollowUp(LocalDate.now(), FollowUpKind.SENT, "문자"));
        repo.save(r);
        return r;
    }

    @Test
    void 저장한_기록을_다시_불러오면_내용이_같다() throws Exception {
        DefectRecord original = savedLeak();

        RecordRepository reopened = new RecordRepository(dir.resolve("data"));
        reopened.loadAll();
        DefectRecord loaded = reopened.findById(original.getId()).orElseThrow();

        assertEquals(DefectType.LEAK, loaded.getDefect().getType());
        assertEquals("욕실 천장", loaded.getDefect().getSubject());
        assertEquals(original.getDefect().getFoundDate(), loaded.getDefect().getFoundDate());
        assertEquals(Status.REPORTED, loaded.getStatus());
        assertEquals("샤워 후 심함", loaded.getMemo());
        assertEquals(original.getPhotos(), loaded.getPhotos());
        assertEquals(1, loaded.getFollowUps().size());
        assertEquals(original.getDefect().getGuide(), loaded.getDefect().getGuide());
    }

    @Test
    void 사진은_기록_폴더로_복사된다() throws Exception {
        DefectRecord r = savedLeak();
        String relative = r.getPhotos().get("물이 샌 자리 전체");
        assertEquals("photos/" + r.getId() + "/01.png", relative);
        assertTrue(Files.exists(repo.resolvePhoto(relative)));

        Files.delete(photo); // 원본을 지워도 기록 쪽 사진은 남는다
        assertTrue(Files.exists(repo.resolvePhoto(relative)));
    }

    @Test
    void 사진이_아닌_파일은_거부한다() throws Exception {
        DefectRecord r = new DefectRecord(TestData.leak());
        assertThrows(InvalidInputException.class,
                () -> repo.importPhoto(r, "물이 샌 자리 전체", TestData.textFile(dir)));
    }

    @Test
    void 깨진_파일이_있어도_나머지는_불러온다() throws Exception {
        savedLeak();
        Files.writeString(dir.resolve("data/records/broken.json"), "{ 이건 JSON이 아님");

        RecordRepository reopened = new RecordRepository(dir.resolve("data"));
        reopened.loadAll();
        assertEquals(1, reopened.findAll().size());
        assertEquals(1, reopened.getLoadErrors().size());
    }

    @Test
    void 검색_필터_집계() throws Exception {
        savedLeak();
        Defect mold = DefectFactory.create(DefectType.MOLD);
        mold.setPlace(Place.ROOM);
        mold.getAnswers().set(Defect.ITEM_Q, "window");
        DefectRecord m = new DefectRecord(mold);
        repo.importPhoto(m, "곰팡이가 생긴 자리 전체", photo);
        m.addFollowUp(new FollowUp(LocalDate.now(), FollowUpKind.REPAIRED, "완료"));
        repo.save(m);

        assertEquals(2, repo.findAll().size());
        assertEquals(1, repo.findOpen().size());
        assertEquals(1, repo.findByType(DefectType.MOLD).size());
        assertEquals(1, repo.findByStatus(Status.DONE).size());
        assertEquals(1, repo.search("욕실").size());
        assertEquals(1, repo.search("샤워").size()); // 메모도 검색된다
        assertEquals(Long.valueOf(1), repo.countByType().get(DefectType.LEAK));
        // 발견일이 최근인 순 (곰팡이는 오늘, 누수는 사흘 전)
        assertEquals(DefectType.MOLD, repo.findAll().get(0).getDefect().getType());
    }

    @Test
    void 삭제하면_파일과_사진이_함께_지워진다() throws Exception {
        DefectRecord r = savedLeak();
        Path photoDir = dir.resolve("data/photos/" + r.getId());
        assertTrue(Files.exists(photoDir));

        repo.delete(r.getId());
        assertTrue(repo.findById(r.getId()).isEmpty());
        assertFalse(Files.exists(photoDir));
        assertFalse(Files.exists(dir.resolve("data/records/" + r.getId() + ".json")));
    }
}
