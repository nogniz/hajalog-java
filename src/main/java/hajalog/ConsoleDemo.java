package hajalog;

import hajalog.export.MessageGenerator;
import hajalog.model.*;
import hajalog.model.types.DefectFactory;
import hajalog.storage.RecordRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * 도메인·저장 기능 확인용 콘솔 예제 (화면 없이 동작 확인).
 * Swing 화면을 붙이기 전에 도메인 클래스가 제대로 동작하는지 출력으로 확인한다.
 */
public class ConsoleDemo {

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
        RecordRepository repo = new RecordRepository(Path.of("hajalog-data"));
        Path samplePhoto = Files.createTempFile("hajalog-sample", ".jpg"); // 예제용 빈 사진 파일
        repo.importPhoto(record, "물이 샌 자리 전체", samplePhoto);
        repo.importPhoto(record, "가까이 (물방울·얼룩)", samplePhoto);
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

        line("9. 저장하고 다시 불러오기 (hajalog-data 폴더)");
        repo.importPhoto(record, "바로 위나 주변", samplePhoto);
        repo.save(record);

        pest.getAnswers().set(Defect.SYMPTOMS_Q, "daily");
        DefectRecord pestRecord = new DefectRecord(pest);
        repo.importPhoto(pestRecord, "벌레가 보인 자리", samplePhoto);
        pestRecord.validate();
        repo.save(pestRecord);

        RecordRepository reopened = new RecordRepository(Path.of("hajalog-data"));
        reopened.loadAll();
        System.out.println("저장 위치: " + reopened.getBaseDir());
        reopened.findAll().forEach(r -> System.out.println("· " + r + " / 사진 " + r.getPhotoCount() + "장"));
        System.out.println("유형별 개수: " + reopened.countByType());
        System.out.println("진행 중인 기록: " + reopened.findOpen().size() + "건");
        System.out.println("'욕실' 검색: " + reopened.search("욕실"));
        DefectRecord loaded = reopened.findById(record.getId()).orElseThrow();
        System.out.println("다시 불러온 누수 기록의 후속 기록: " + loaded.getFollowUps());
        System.out.println("다시 불러온 대응 안내 첫 줄: " + loaded.getDefect().getGuide().get(0));
        if (!reopened.getLoadErrors().isEmpty()) System.out.println("읽지 못한 파일: " + reopened.getLoadErrors());
    }

    private static void line(String title) {
        System.out.println("\n==== " + title + " ====");
    }
}
