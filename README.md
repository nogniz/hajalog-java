# 하자로그 (Java 데스크톱 버전)

자바프로그래밍 자유프로젝트. 자취방 하자를 유형별 안내에 따라 기록하고,
대응 안내·집주인 메시지·PDF 보고서를 만드는 Java Swing 프로그램.

## 실행
자세한 내용은 [실행가이드.md](실행가이드.md) 참고.

- 실행 파일: `java -jar hajalog.jar` (또는 Windows에서 `실행.bat` 더블클릭) — Java 17 이상 필요
- 소스에서: `gradlew run` / 테스트: `gradlew test`
- 제출용 압축 파일 만들기: `gradlew submission` → `build/submission/hajalog-java.zip`

기록과 사진은 실행 폴더의 `hajalog-data/`에 저장된다. (git에는 올라가지 않음)

## 화면
1. 기록 목록 — 상태·유형 필터, 검색, 상태별 개수
2. 유형 선택 — 누수·곰팡이·보일러·가전·벌레
3. 입력 — 장소, 발견일, 항목, 상태, 유형별 추가 질문(답에 따라 나타남), 촬영 항목별 사진, 메모
4. 상세 — 대응 안내, 기록 내용, 사진, 진행 기록(후속 기록), 집주인 메시지(짧게/자세히, 복사), PDF 보고서 저장

## 구조
```
src/main/java/hajalog/
├─ Main.java                  프로그램 실행 (Swing)
├─ ConsoleDemo.java           콘솔 확인용 예제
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
├─ ui/
│  ├─ MainFrame.java          창 + CardLayout 화면 전환
│  ├─ ListPanel / TypePanel / FormPanel / DetailPanel   화면 4개
│  ├─ FollowUpDialog.java     후속 기록 추가 창
│  ├─ Theme / FlatButton / Chip / ChipGroup / Column / PhotoView   공통 모양
│  ├─ AppSettings.java        방 이름 설정 저장
│  └─ SampleData.java         예제 기록 만들기
└─ export/
   ├─ Exportable.java         내보내기 인터페이스
   ├─ MessageGenerator.java   집주인 메시지 생성
   ├─ PdfExporter.java        PDF 보고서 (Apache PDFBox)
   └─ KoreanFonts.java        PDF용 한글 글꼴 찾기
src/test/java/hajalog/        JUnit 5 테스트 22개
```

## 진행
- [x] 1일차: 도메인 클래스, 유형 5개, 메시지 생성
- [x] 2일차: JSON 저장·불러오기 (Gson), 사진 폴더 복사, RecordRepository
- [x] 3~4일차: Swing 화면 4개, 후속 기록 창, 메시지 복사
- [x] 5일차: PDF 보고서 (PDFBox), JUnit 테스트 22개, 예제 기록, 실행 파일·실행 가이드
- [ ] 6일차: 마무리, 시연 영상, 보고서
