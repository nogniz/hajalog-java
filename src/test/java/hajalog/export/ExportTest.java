package hajalog.export;

import hajalog.TestData;
import hajalog.model.DefectRecord;
import hajalog.storage.RecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class ExportTest {

    @TempDir
    Path dir;

    @Test
    void 짧은_메시지에는_방_이름_위치_상태가_들어간다() {
        DefectRecord r = new DefectRecord(TestData.leak());
        String msg = new MessageGenerator("302호", MessageGenerator.Style.SHORT).export(r);
        assertTrue(msg.startsWith("안녕하세요, 302호 세입자입니다."));
        assertTrue(msg.contains("욕실 천장에 물이 새서 연락드려요."));
        assertTrue(msg.contains("물이 떨어짐, 점점 번짐"));
    }

    @Test
    void 자세한_메시지에는_내용과_부탁이_목록으로_들어간다() {
        DefectRecord r = new DefectRecord(TestData.leak());
        String msg = new MessageGenerator("", MessageGenerator.Style.DETAILED).export(r);
        assertTrue(msg.startsWith("안녕하세요, 세입자입니다."));
        assertTrue(msg.contains("[내용]\n- 새는 곳: 천장"));
        assertTrue(msg.contains("[부탁드리는 것]\n- 누수 원인 확인과 수리"));
    }

    @Test
    void PDF_보고서를_만든다() throws Exception {
        assumeTrue(KoreanFonts.available(), "한글 글꼴이 없는 환경에서는 건너뜀");
        RecordRepository repo = new RecordRepository(dir.resolve("data"));
        DefectRecord r = new DefectRecord(TestData.leak());
        repo.importPhoto(r, "물이 샌 자리 전체", TestData.tinyPng(dir, "p.png"));

        Path pdf = new PdfExporter(repo::resolvePhoto, dir.resolve("out/report.pdf")).export(r);
        assertTrue(Files.size(pdf) > 1000);
        assertEquals("%PDF", new String(Files.readAllBytes(pdf), 0, 4));
    }

    @Test
    void PDF_기본_파일_이름() {
        DefectRecord r = new DefectRecord(TestData.leak());
        String name = PdfExporter.defaultFileName(r);
        assertTrue(name.startsWith("하자보고서_욕실_천장_"));
        assertTrue(name.endsWith(".pdf"));
    }
}
