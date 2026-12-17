package hajalog;

import hajalog.export.MessageGenerator;
import hajalog.model.*;
import hajalog.model.types.DefectFactory;

import java.time.LocalDate;

/**
 * 1일차 확인용 콘솔 실행 파일.
 * Swing 화면을 붙이기 전에 도메인 클래스가 제대로 동작하는지 출력으로 확인한다.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        line("1. 유형별 촬영 가이드 (다형성: Defect 타입 하나로 5개 유형을 다룬다)");
        for (DefectType type : DefectType.values()) {
            Defect d = DefectFactory.create(type);
            System.out.println("- " + type.getLabel() + " → " + d.getRequiredPhotos());
        }

        line("2. 누수 기록 만들기");
        Defect leak = DefectFactory.create(DefectType.LEAK);
        leak.setPlace(Place.BATHROOM);
        leak.setFoundDate(LocalDate.now().minusDays(3));
        leak.getAnswers().set(Defect.ITEM_Q, "ceiling");
        leak.getAnswers().set(Defect.SYMPTOMS_Q, "dripping", "spreading");
        leak.getAnswers().set("source", Answers.UNKNOWN);
        leak.getAnswers().set("electric", "yes");

        DefectRecord record = new DefectRecord(leak, LocalDate.now().minusDays(3));
        record.setMemo("샤워 후에 특히 많이 떨어져요.");

        line("3. 입력 검사 (사진이 없으면 예외)");
        try {
            record.validate();
        } catch (InvalidInputException e) {
            System.out.println("경고: " + e.getMessage());
        }
        record.attachPhoto("물이 샌 자리 전체", "photos/01.jpg");
        record.attachPhoto("가까이 (물방울·얼룩)", "photos/02.jpg");
        record.validate();
        System.out.println("통과. 아직 안 찍은 사진: " + record.getMissingPhotos());

        line("4. 대응 안내 (답변에 따라 달라진다)");
        leak.getGuide().forEach(t -> System.out.println("· " + t));

        line("5. 집주인 메시지 - 짧게");
        System.out.println(new MessageGenerator("302호", MessageGenerator.Style.SHORT).export(record));

        line("6. 집주인 메시지 - 자세히");
        System.out.println(new MessageGenerator("302호", MessageGenerator.Style.DETAILED).export(record));

        line("7. 후속 기록");
        record.addFollowUp(new FollowUp(LocalDate.now().minusDays(2), FollowUpKind.SENT, "문자로 전달함"));
        record.addFollowUp(new FollowUp(LocalDate.now(), FollowUpKind.REPAIRED, "윗집 배관 교체 완료"));
        record.getFollowUps().forEach(f -> System.out.println("· " + f));
        System.out.println("현재 상태: " + record.getStatus().getLabel());

        line("8. 벌레 유형 조사 처리");
        Defect pest = DefectFactory.create(DefectType.PEST);
        pest.setPlace(Place.KITCHEN);
        pest.getAnswers().set(Defect.ITEM_Q, "cockroach");
        System.out.println(pest.getSubject() + "에 " + pest.getIssuePhrase() + " 연락드려요.");
        pest.getAnswers().set(Defect.ITEM_Q, "fly");
        System.out.println(pest.getSubject() + "에 " + pest.getIssuePhrase() + " 연락드려요.");
    }

    private static void line(String title) {
        System.out.println("\n==== " + title + " ====");
    }
}
