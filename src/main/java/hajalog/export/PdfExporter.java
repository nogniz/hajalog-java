package hajalog.export;

import hajalog.model.Defect;
import hajalog.model.DefectRecord;
import hajalog.model.FollowUp;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import java.awt.Color;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 하자 기록을 PDF 보고서로 만든다 (Apache PDFBox 사용).
 * 기록 내용, 부탁드리는 것, 사진, 진행 기록을 A4 페이지에 차례로 배치한다.
 */
public class PdfExporter implements Exportable<Path> {

    private static final Color INK = new Color(0x1E1D1B);
    private static final Color MUTE = new Color(0x6F6A62);
    private static final Color LINE = new Color(0xD9D3C8);
    private static final Color ACCENT = new Color(0xB0472F);

    private final Function<String, Path> photoResolver; // 저장된 상대 경로 → 실제 파일
    private final Path target;

    /**
     * @param photoResolver 기록에 저장된 사진 경로를 실제 파일 경로로 바꾸는 함수 (예: repo::resolvePhoto)
     * @param target        저장할 PDF 파일 경로
     */
    public PdfExporter(Function<String, Path> photoResolver, Path target) {
        this.photoResolver = photoResolver;
        this.target = target;
    }

    /** 저장 대화상자에 미리 넣어 둘 파일 이름 (예: 하자보고서_욕실_천장_2026-12-12.pdf) */
    public static String defaultFileName(DefectRecord r) {
        String subject = r.getDefect().getSubject().replaceAll("[\\\\/:*?\"<>|·]", "").replace(' ', '_');
        return "하자보고서_" + subject + "_" + r.getDefect().getFoundDate() + ".pdf";
    }

    @Override
    public Path export(DefectRecord r) throws IOException {
        Path regular = KoreanFonts.regular();
        if (regular == null) {
            throw new IOException("PDF에 쓸 한글 글꼴(.ttf)을 찾지 못했어요. 맑은 고딕이나 나눔고딕을 설치해 주세요.");
        }
        try (PDDocument doc = new PDDocument()) {
            PDFont font = PDType0Font.load(doc, regular.toFile());
            PDFont bold = PDType0Font.load(doc, KoreanFonts.bold().toFile());
            Layout page = new Layout(doc, font, bold);
            write(r, page);
            page.finish("하자로그 · 기록 번호 " + r.getId());
            if (target.getParent() != null) Files.createDirectories(target.getParent());
            doc.save(target.toFile());
        }
        return target;
    }

    private void write(DefectRecord r, Layout p) throws IOException {
        Defect d = r.getDefect();

        // 제목
        p.line("하자 기록 보고서", p.bold, 10, ACCENT);
        p.gap(4);
        p.paragraph(d.getSubject(), p.bold, 22, INK, 0, p.contentWidth());
        p.gap(2);
        p.line(d.getType().getLabel() + "  ·  발견 " + d.getFoundDate() + "  ·  상태 " + r.getStatus().getLabel()
                + "  ·  작성 " + LocalDate.now(), p.font, 10, MUTE);
        p.gap(10);
        p.rule(INK, 1f);
        p.gap(16);

        // 기록 내용
        p.section("기록 내용");
        for (String fact : d.getFacts()) {
            int colon = fact.indexOf(": ");
            if (colon > 0) p.keyValue(fact.substring(0, colon), fact.substring(colon + 2));
            else p.paragraph(fact, p.font, 11, INK, 0, p.contentWidth());
        }
        if (!r.getMemo().isEmpty()) p.keyValue("메모", r.getMemo());
        p.gap(14);

        // 부탁드리는 것
        p.section("부탁드리는 것");
        for (String req : d.getDefaultRequests()) p.bullet(req);
        p.gap(14);

        // 사진
        p.section("사진");
        List<String[]> photos = new ArrayList<>(); // [설명, 상대 경로]
        for (Map.Entry<String, String> e : r.getPhotos().entrySet()) photos.add(new String[]{e.getKey(), e.getValue()});
        for (FollowUp f : r.getFollowUps()) {
            for (String path : f.getPhotoPaths()) photos.add(new String[]{f.getDate() + " " + f.getKind().getLabel(), path});
        }
        if (photos.isEmpty()) {
            p.line("첨부한 사진이 없습니다.", p.font, 11, MUTE);
        } else {
            for (int i = 0; i < photos.size(); i += 2) {
                p.photoRow(photos.get(i), i + 1 < photos.size() ? photos.get(i + 1) : null, photoResolver);
            }
        }
        p.gap(14);

        // 진행 기록
        p.section("진행 기록");
        p.timelineRow(r.getCreatedDate().toString(), "처음 기록", "사진 " + r.getPhotos().size() + "장");
        for (FollowUp f : r.getFollowUps()) {
            String memo = f.getMemo();
            if (!f.getPhotoPaths().isEmpty()) memo += (memo.isEmpty() ? "" : " · ") + "사진 " + f.getPhotoPaths().size() + "장";
            p.timelineRow(f.getDate().toString(), f.getKind().getLabel(), memo);
        }
        p.gap(22);
        p.rule(LINE, 0.6f);
        p.gap(8);
        p.paragraph("이 보고서는 하자로그로 작성했습니다. 사진은 촬영 원본을 기록 폴더에 복사해 보관하고 있으며, "
                + "원인이나 책임을 판단한 문서가 아닙니다.", p.font, 9, MUTE, 0, p.contentWidth());
    }

    // ------------------------------------------------------------------
    // 페이지 배치 도우미: 현재 y 위치를 기억하며 위에서 아래로 그려 나가고, 자리가 모자라면 새 페이지를 만든다.
    // ------------------------------------------------------------------

    private static class Layout {
        static final float W = PDRectangle.A4.getWidth();
        static final float H = PDRectangle.A4.getHeight();
        static final float MARGIN = 54;
        static final float BOTTOM = 60; // 아래 여백 (꼬리말 자리 포함)

        final PDDocument doc;
        final PDFont font, bold;
        PDPageContentStream cs;
        float y;

        Layout(PDDocument doc, PDFont font, PDFont bold) throws IOException {
            this.doc = doc;
            this.font = font;
            this.bold = bold;
            newPage();
        }

        float contentWidth() { return W - MARGIN * 2; }

        void newPage() throws IOException {
            if (cs != null) cs.close();
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            cs = new PDPageContentStream(doc, page);
            y = H - MARGIN;
        }

        /** 높이 h만큼 그릴 자리가 없으면 다음 페이지로 */
        void ensure(float h) throws IOException {
            if (y - h < BOTTOM) newPage();
        }

        void gap(float h) { y -= h; }

        void section(String title) throws IOException {
            ensure(40);
            line(title, bold, 13, INK);
            gap(4);
            rule(LINE, 0.6f);
            gap(10);
        }

        /** 한 줄 (넘치면 줄바꿈) */
        void line(String text, PDFont f, float size, Color color) throws IOException {
            paragraph(text, f, size, color, 0, contentWidth());
        }

        /** x 위치부터 width 폭 안에서 줄바꿈하며 쓴다 */
        void paragraph(String text, PDFont f, float size, Color color, float x, float width) throws IOException {
            float lineH = size * 1.5f;
            for (String l : wrap(text, f, size, width)) {
                ensure(lineH);
                y -= size;
                draw(l, f, size, color, MARGIN + x, y);
                y -= lineH - size;
            }
        }

        void keyValue(String key, String value) throws IOException {
            float keyW = 96, size = 11, lineH = size * 1.55f;
            List<String> lines = wrap(value, font, size, contentWidth() - keyW);
            ensure(lineH * Math.min(lines.size(), 3));
            float top = y;
            draw(key, font, size, MUTE, MARGIN, top - size);
            for (String l : lines) {
                ensure(lineH);
                y -= size;
                draw(l, font, size, INK, MARGIN + keyW, y);
                y -= lineH - size;
            }
        }

        void bullet(String text) throws IOException {
            float size = 11;
            ensure(size * 1.6f);
            draw("–", bold, size, ACCENT, MARGIN, y - size);
            paragraph(text, font, size, INK, 14, contentWidth() - 14);
        }

        void timelineRow(String date, String kind, String memo) throws IOException {
            float size = 11, lineH = size * 1.6f;
            List<String> lines = wrap(memo, font, size, contentWidth() - 190);
            ensure(lineH);
            float base = y - size;
            draw(date, font, size, MUTE, MARGIN, base);
            draw(kind, bold, size, INK, MARGIN + 90, base);
            for (String l : lines) {
                ensure(lineH);
                y -= size;
                draw(l, font, size, INK, MARGIN + 190, y);
                y -= lineH - size;
            }
            if (lines.isEmpty()) y -= lineH;
        }

        /** 사진 두 장을 한 줄에 배치 (두 번째는 없을 수 있음) */
        void photoRow(String[] left, String[] right, Function<String, Path> resolver) throws IOException {
            float gapX = 16, boxW = (contentWidth() - gapX) / 2, boxH = 170, captionH = 20;
            ensure(boxH + captionH + 10);
            float top = y;
            photo(left, MARGIN, top, boxW, boxH, resolver);
            if (right != null) photo(right, MARGIN + boxW + gapX, top, boxW, boxH, resolver);
            y = top - boxH - captionH - 12;
        }

        private void photo(String[] item, float x, float top, float w, float h, Function<String, Path> resolver) throws IOException {
            float bottom = top - h;
            cs.setNonStrokingColor(new Color(0xF2EEE7));
            cs.addRect(x, bottom, w, h);
            cs.fill();
            Path file = resolver.apply(item[1]);
            PDImageXObject img = null;
            try {
                if (file != null && Files.isRegularFile(file)) img = PDImageXObject.createFromFileByContent(file.toFile(), doc);
            } catch (IOException | IllegalArgumentException e) {
                img = null; // 읽을 수 없는 사진은 안내 글자로 대신한다
            }
            if (img != null) {
                float scale = Math.min(w / img.getWidth(), h / img.getHeight());
                float iw = img.getWidth() * scale, ih = img.getHeight() * scale;
                cs.drawImage(img, x + (w - iw) / 2, bottom + (h - ih) / 2, iw, ih);
            } else {
                String msg = "사진을 열 수 없음";
                draw(msg, font, 10, MUTE, x + (w - textWidth(msg, font, 10)) / 2, bottom + h / 2 - 4);
            }
            cs.setStrokingColor(LINE);
            cs.setLineWidth(0.6f);
            cs.addRect(x, bottom, w, h);
            cs.stroke();
            String caption = wrap(item[0], font, 9.5f, w).get(0);
            draw(caption, font, 9.5f, MUTE, x, bottom - 14);
        }

        void rule(Color color, float width) throws IOException {
            ensure(4);
            cs.setStrokingColor(color);
            cs.setLineWidth(width);
            cs.moveTo(MARGIN, y);
            cs.lineTo(W - MARGIN, y);
            cs.stroke();
        }

        /** 모든 페이지 아래에 꼬리말과 쪽 번호를 넣고 마무리 */
        void finish(String footer) throws IOException {
            cs.close();
            int total = doc.getNumberOfPages();
            for (int i = 0; i < total; i++) {
                try (PDPageContentStream fcs = new PDPageContentStream(doc, doc.getPage(i),
                        PDPageContentStream.AppendMode.APPEND, true, true)) {
                    cs = fcs;
                    draw(footer, font, 8.5f, MUTE, MARGIN, 32);
                    String num = (i + 1) + " / " + total;
                    draw(num, font, 8.5f, MUTE, W - MARGIN - textWidth(num, font, 8.5f), 32);
                }
            }
        }

        // ---- 글자 ----

        void draw(String text, PDFont f, float size, Color color, float x, float baseline) throws IOException {
            String s = safe(text, f);
            if (s.isEmpty()) return;
            cs.beginText();
            cs.setFont(f, size);
            cs.setNonStrokingColor(color);
            cs.newLineAtOffset(x, baseline);
            cs.showText(s);
            cs.endText();
        }

        static float textWidth(String text, PDFont f, float size) throws IOException {
            return f.getStringWidth(safe(text, f)) / 1000f * size;
        }

        /** 폭에 맞게 줄을 나눈다. 띄어쓰기에서 먼저 끊고, 한 단어가 너무 길면 글자 단위로 끊는다. */
        static List<String> wrap(String text, PDFont f, float size, float maxWidth) throws IOException {
            List<String> lines = new ArrayList<>();
            if (text == null || text.isEmpty()) return lines;
            for (String para : text.split("\n")) {
                StringBuilder cur = new StringBuilder();
                for (String word : para.split(" ")) {
                    String candidate = cur.isEmpty() ? word : cur + " " + word;
                    if (textWidth(candidate, f, size) <= maxWidth) {
                        cur.setLength(0);
                        cur.append(candidate);
                        continue;
                    }
                    if (!cur.isEmpty()) {
                        lines.add(cur.toString());
                        cur.setLength(0);
                    }
                    // 단어 자체가 길면 글자 단위로 끊는다
                    for (int i = 0; i < word.length(); ) {
                        int cp = word.codePointAt(i);
                        String ch = new String(Character.toChars(cp));
                        if (!cur.isEmpty() && textWidth(cur + ch, f, size) > maxWidth) {
                            lines.add(cur.toString());
                            cur.setLength(0);
                        }
                        cur.append(ch);
                        i += Character.charCount(cp);
                    }
                }
                lines.add(cur.toString());
            }
            return lines;
        }

        /** 글꼴에 없는 글자(이모지 등)는 '?'로 바꾼다 */
        static String safe(String text, PDFont f) {
            StringBuilder b = new StringBuilder();
            text.codePoints().forEach(cp -> {
                if (cp == '\t' || cp == '\r') {
                    b.append(' ');
                    return;
                }
                String ch = new String(Character.toChars(cp));
                try {
                    f.encode(ch);
                    b.append(ch);
                } catch (IOException | IllegalArgumentException e) {
                    b.append('?');
                }
            });
            return b.toString();
        }
    }
}
