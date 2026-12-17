package hajalog.export;

import hajalog.model.Defect;
import hajalog.model.DefectRecord;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 집주인에게 보낼 문자를 만든다.
 * 원인이나 책임을 단정하지 않고, 사실과 부탁을 짧고 정중하게 쓴다.
 */
public class MessageGenerator implements Exportable<String> {

    public enum Style {
        SHORT,    // 짧은 문자
        DETAILED  // 내용 목록이 들어간 자세한 문자
    }

    private static final DateTimeFormatter MD = DateTimeFormatter.ofPattern("M월 d일");

    private final String roomName; // 예: "302호". 비어 있으면 인사말에서 뺀다
    private final Style style;

    public MessageGenerator(String roomName, Style style) {
        this.roomName = roomName == null ? "" : roomName.trim();
        this.style = style;
    }

    @Override
    public String export(DefectRecord record) {
        Defect d = record.getDefect();
        List<String> paragraphs = new ArrayList<>();

        String greeting = roomName.isEmpty() ? "안녕하세요, 세입자입니다." : "안녕하세요, " + roomName + " 세입자입니다.";
        String opening = d.getSubject() + "에 " + d.getIssuePhrase() + " 연락드려요.";

        if (style == Style.SHORT) {
            List<String> first = new ArrayList<>(List.of(greeting, opening));
            if (!d.getSymptomNames().isEmpty()) first.add("현재 상태: " + String.join(", ", d.getSymptomNames()) + ".");
            addIfPresent(first, d.getUsableSentence());
            first.add(noticedSentence(d.getFoundDate()));
            paragraphs.add(String.join(" ", first));
            paragraphs.add(photoSentence(record) + "확인해 보시고 수리 가능한 일정 알려주시면 감사하겠습니다.");
        } else {
            paragraphs.add(greeting + " " + opening);
            paragraphs.add("[내용]\n" + bullets(d.getFacts()));
            if (!record.getMemo().isEmpty()) paragraphs.add("[메모]\n" + record.getMemo());
            paragraphs.add("[부탁드리는 것]\n" + bullets(d.getDefaultRequests()));
            paragraphs.add(photoSentence(record) + "확인 후 답변 주시면 감사하겠습니다.");
        }
        return String.join("\n\n", paragraphs);
    }

    private static String noticedSentence(LocalDate found) {
        LocalDate today = LocalDate.now();
        if (found.equals(today)) return "오늘 발견했어요.";
        return found.format(MD) + "부터 이런 상태예요.";
    }

    private static String photoSentence(DefectRecord record) {
        int n = record.getPhotoCount();
        return n == 0 ? "" : "사진 " + n + "장 함께 보내드려요. ";
    }

    private static String bullets(List<String> lines) {
        return String.join("\n", lines.stream().map(s -> "- " + s).toList());
    }

    private static void addIfPresent(List<String> list, String value) {
        if (value != null && !value.isBlank()) list.add(value);
    }
}
