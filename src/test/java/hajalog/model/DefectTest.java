package hajalog.model;

import hajalog.TestData;
import hajalog.model.types.DefectFactory;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DefectTest {

    @Test
    void 모든_유형은_촬영_항목과_대응_안내를_가진다() {
        for (DefectType type : DefectType.values()) {
            Defect d = DefectFactory.create(type);
            assertEquals(type, d.getType());
            assertFalse(d.getRequiredPhotos().isEmpty(), type + " 촬영 항목");
            assertFalse(d.getGuide().isEmpty(), type + " 대응 안내");
            assertFalse(d.getDefaultRequests().isEmpty(), type + " 부탁 문구");
        }
    }

    @Test
    void 답변에_따라_대응_안내가_달라진다() {
        Defect d = TestData.leak();
        assertTrue(d.getGuide().stream().anyMatch(t -> t.contains("차단기")));

        d.getAnswers().set("electric", "no");
        assertTrue(d.getGuide().stream().noneMatch(t -> t.contains("차단기")));
    }

    @Test
    void 조건이_붙은_질문은_조건을_만족할_때만_보인다() {
        Defect boiler = DefectFactory.create(DefectType.BOILER);
        assertTrue(boiler.getVisibleQuestions().isEmpty());

        boiler.getAnswers().set(Defect.SYMPTOMS_Q, "error");
        assertEquals(List.of("error_code"), boiler.getVisibleQuestions().stream().map(Question::getId).toList());
    }

    @Test
    void 메시지에_쓰는_위치와_항목() {
        Defect d = TestData.leak();
        assertEquals("욕실 천장", d.getSubject());
        assertEquals("천장", d.getItemName());
        assertEquals(List.of("물이 떨어짐", "점점 번짐"), d.getSymptomNames());
    }

    @Test
    void 벌레_이름에_맞는_조사를_붙인다() {
        Defect pest = DefectFactory.create(DefectType.PEST);
        pest.getAnswers().set(Defect.ITEM_Q, "cockroach");
        assertEquals("바퀴벌레가 자꾸 나와서", pest.getIssuePhrase());
        pest.getAnswers().set(Defect.ITEM_Q, "silverfish");
        assertEquals("좀벌레가 자꾸 나와서", pest.getIssuePhrase());
        pest.getAnswers().set(Defect.ITEM_Q, "ant");
        assertEquals("개미가 자꾸 나와서", pest.getIssuePhrase());
        pest.setPlace(Place.KITCHEN);
        assertEquals("주방", pest.getSubject()); // 벌레 이름은 위치에 넣지 않는다
    }

    @Test
    void 필수_입력이_빠지면_예외() {
        Defect d = DefectFactory.create(DefectType.MOLD);
        assertThrows(InvalidInputException.class, d::validate); // 장소 없음

        d.setPlace(Place.ROOM);
        assertThrows(InvalidInputException.class, d::validate); // 항목 없음

        d.getAnswers().set(Defect.ITEM_Q, "wall");
        d.getAnswers().set(Defect.SYMPTOMS_Q, "black");
        d.setFoundDate(LocalDate.now().plusDays(1));
        InvalidInputException e = assertThrows(InvalidInputException.class, d::validate);
        assertTrue(e.getMessage().contains("오늘보다"));

        d.setFoundDate(LocalDate.now());
        assertDoesNotThrow(d::validate);
    }

    @Test
    void 모름을_고르면_모름으로_표시된다() {
        Defect d = TestData.leak();
        d.getAnswers().set("source", Answers.UNKNOWN);
        assertTrue(d.getFacts().contains("추정 원인: 모름"));
    }
}
