# 하자로그 (Java 데스크톱 버전)

자바프로그래밍 자유프로젝트. 자취방 하자를 유형별 안내에 따라 기록하고,
대응 안내·집주인 메시지·PDF 보고서를 만드는 Java Swing 프로그램.

## 실행
IntelliJ에서 폴더를 Gradle 프로젝트로 열고 `hajalog.Main` 실행.
(지금은 콘솔 확인용 Main. Swing 화면은 3일차에 붙인다.)
실행하면 프로젝트 폴더에 `hajalog-data/`가 생기고 예제 기록이 저장된다. (git에는 올라가지 않음)

## 구조
```
src/main/java/hajalog/
├─ Main.java                  콘솔 확인용 실행 파일
├─ model/
│  ├─ Defect.java             하자 공통 추상 클래스
│  ├─ DefectRecord.java       기록 1건 (사진·메모·상태·후속 기록)
│  ├─ FollowUp.java           후속 기록
│  ├─ Answers / Question / Tip / Option
│  ├─ DefectType / Place / Status / FollowUpKind / QuestionType   (enum)
│  ├─ InvalidInputException   사용자 정의 예외
│  └─ types/                  LeakDefect, MoldDefect, BoilerDefect,
│                             ApplianceDefect, PestDefect, DefectFactory
├─ storage/
│  ├─ Repository.java         저장소 공통 인터페이스 (제네릭)
│  ├─ RecordRepository.java   JSON 저장·불러오기, 사진 복사, 검색·정렬·집계
│  └─ RecordData / RecordMapper   JSON 모양과 변환
└─ export/
   ├─ Exportable.java         내보내기 인터페이스
   └─ MessageGenerator.java   집주인 메시지 생성
```

## 진행
- [x] 1일차: 도메인 클래스, 유형 5개, 메시지 생성
- [x] 2일차: JSON 저장·불러오기 (Gson), 사진 폴더 복사, RecordRepository
- [ ] 3~4일차: Swing 화면 4개
- [ ] 5일차: PDF 출력 (OpenPDF), JUnit 테스트
- [ ] 6일차: 마무리, 시연 영상, 보고서
