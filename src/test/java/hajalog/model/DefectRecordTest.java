package hajalog.model;

import hajalog.TestData;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DefectRecordTest {

    @Test
    void 사진이_없으면_저장할_수_없다() throws Exception {
        DefectRecord r = new DefectRecord(TestData.leak());
        InvalidInputException e = assertThrows(InvalidInputException.class, r::validate);
        assertTrue(e.getMessage().contains("사진"));

        r.attachPhoto("물이 샌 자리 전체", "photos/x/01.jpg");
        assertDoesNotThrow(r::validate);
        assertEquals(2, r.getMissingPhotos().size());
    }

    @Test
    void 없는_촬영_항목에는_사진을_붙일_수_없다() {
        DefectRecord r = new DefectRecord(TestData.leak());
        assertThrows(InvalidInputException.class, () -> r.attachPhoto("엉뚱한 항목", "a.jpg"));
    }

    @Test
    void 후속_기록에_따라_상태가_바뀐다() throws Exception {
        DefectRecord r = new DefectRecord(TestData.leak(), LocalDate.now().minusDays(3));
        assertEquals(Status.RECORDED, r.getStatus());

        r.addFollowUp(new FollowUp(LocalDate.now().minusDays(2), FollowUpKind.SENT, "문자"));
        assertEquals(Status.REPORTED, r.getStatus());

        r.addFollowUp(new FollowUp(LocalDate.now().minusDays(1), FollowUpKind.CHANGE, "번짐"));
        assertEquals(Status.REPORTED, r.getStatus()); // '변화'는 상태를 바꾸지 않는다

        r.addFollowUp(new FollowUp(LocalDate.now(), FollowUpKind.REPAIRED, "교체"));
        assertEquals(Status.DONE, r.getStatus());
        assertEquals(LocalDate.now().minusDays(2), r.getLastSentDate());
    }

    @Test
    void 후속_기록은_날짜순으로_정렬된다() throws Exception {
        DefectRecord r = new DefectRecord(TestData.leak(), LocalDate.now().minusDays(5));
        r.addFollowUp(new FollowUp(LocalDate.now(), FollowUpKind.CHANGE, "나중"));
        r.addFollowUp(new FollowUp(LocalDate.now().minusDays(4), FollowUpKind.CHANGE, "먼저"));
        assertEquals("먼저", r.getFollowUps().get(0).getMemo());
    }

    @Test
    void 잘못된_날짜의_후속_기록은_거부한다() {
        DefectRecord r = new DefectRecord(TestData.leak(), LocalDate.now().minusDays(1));
        assertThrows(InvalidInputException.class,
                () -> r.addFollowUp(new FollowUp(LocalDate.now().minusDays(2), FollowUpKind.CHANGE, "기록 전")));
        assertThrows(InvalidInputException.class,
                () -> r.addFollowUp(new FollowUp(LocalDate.now().plusDays(1), FollowUpKind.CHANGE, "미래")));
        assertTrue(r.getFollowUps().isEmpty());
    }
}
