package hajalog.ui;

import hajalog.export.MessageGenerator;
import hajalog.export.PdfExporter;
import hajalog.model.*;
import hajalog.storage.RecordRepository;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * ④ 상세 화면: 대응 안내, 기록 내용, 사진, 진행 기록(후속 기록), 집주인 메시지.
 */
public class DetailPanel extends JPanel {

    private final MainFrame app;
    private final RecordRepository repo;
    private final AppSettings settings;
    private final DefectRecord record;
    private final Defect defect;

    private final JTextArea message = Theme.textArea(12);
    private MessageGenerator.Style style = MessageGenerator.Style.SHORT;

    public DetailPanel(MainFrame app, RecordRepository repo, AppSettings settings, DefectRecord record) {
        super(new BorderLayout());
        this.app = app;
        this.repo = repo;
        this.settings = settings;
        this.record = record;
        this.defect = record.getDefect();
        setBackground(Theme.BG);

        FlatButton back = FlatButton.ghost("← 목록으로");
        back.addActionListener(e -> app.showList());
        FlatButton followUp = FlatButton.primary("후속 기록 추가");
        followUp.addActionListener(e -> addFollowUp());
        FlatButton pdf = FlatButton.secondary("PDF 보고서 저장");
        pdf.addActionListener(e -> savePdf());
        FlatButton delete = FlatButton.danger("삭제");
        delete.addActionListener(e -> deleteRecord());

        String sub = defect.getType().getLabel() + " · 발견 " + defect.getFoundDate()
                + " · 상태: " + record.getStatus().getLabel();
        JPanel top = Theme.topBar(back, defect.getSubject(), sub, delete, pdf, followUp);
        add(top, BorderLayout.NORTH);

        // 왼쪽: 안내·내용·사진·진행 기록 / 오른쪽: 메시지
        Column leftCol = new Column(16);
        leftCol.add(Theme.card("지금 해 두면 좋은 것", guideList()));
        leftCol.add(Theme.card("기록 내용", factList()));
        leftCol.add(Theme.card("사진", photoStrip()));
        leftCol.add(Theme.card("진행 기록", timeline()));

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        body.setBorder(Theme.pad(22, 28, 28, 28));
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.NORTH;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.weightx = 0.56;
        c.insets = new Insets(0, 0, 0, 16);
        body.add(leftCol, c);
        c.gridx = 1;
        c.weightx = 0.44;
        c.insets = new Insets(0, 0, 0, 0);
        body.add(Theme.card("집주인에게 보낼 메시지", messageBox()), c);
        c.gridx = 0;
        c.gridy = 1;
        c.weighty = 1;
        body.add(Box.createGlue(), c);

        add(Theme.scroll(body), BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------
    // 왼쪽 카드들
    // ------------------------------------------------------------------

    private JComponent guideList() {
        Column col = new Column(8);
        for (String tip : defect.getGuide()) col.add(bullet(tip));
        col.add(Theme.wrap("앱의 안내는 일반적인 참고 정보예요. 원인 판단이나 전문가 진단을 대신하지 않아요.", 420, 12, Theme.MUTE));
        return col;
    }

    private JComponent factList() {
        Column col = new Column(6);
        for (String fact : defect.getFacts()) {
            int colon = fact.indexOf(": ");
            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setOpaque(false);
            JLabel key = Theme.muted(colon > 0 ? fact.substring(0, colon) : "");
            key.setPreferredSize(new Dimension(110, key.getPreferredSize().height));
            row.add(key, BorderLayout.WEST);
            row.add(Theme.body(colon > 0 ? fact.substring(colon + 2) : fact), BorderLayout.CENTER);
            col.add(row);
        }
        if (!record.getMemo().isEmpty()) {
            col.add(Box.createVerticalStrut(4));
            col.add(Theme.muted("메모"));
            col.add(Theme.wrap(record.getMemo(), 400, 14, Theme.INK));
        }
        return col;
    }

    private JComponent photoStrip() {
        JPanel strip = new JPanel(new GridLayout(0, 3, 10, 10));
        strip.setOpaque(false);
        for (Map.Entry<String, String> e : record.getPhotos().entrySet()) {
            strip.add(photoTile(e.getKey(), e.getValue()));
        }
        for (FollowUp f : record.getFollowUps()) {
            for (String path : f.getPhotoPaths()) strip.add(photoTile(f.getDate() + " " + f.getKind().getLabel(), path));
        }
        if (strip.getComponentCount() == 0) return Theme.muted("첨부한 사진이 없어요.");
        List<String> missing = record.getMissingPhotos();
        if (missing.isEmpty()) return strip;
        Column col = new Column(10);
        col.add(strip);
        col.add(Theme.muted("아직 안 찍은 사진: " + String.join(", ", missing)));
        return col;
    }

    private JComponent photoTile(String caption, String relativePath) {
        PhotoView view = new PhotoView(150, 110);
        view.show(repo.resolvePhoto(relativePath));
        Column col = new Column(4);
        col.add(view);
        col.add(Theme.label(caption, Font.PLAIN, 12, Theme.MUTE));
        return col;
    }

    private JComponent timeline() {
        Column col = new Column(10);
        col.add(timelineRow(record.getCreatedDate(), "처음 기록", "사진 " + record.getPhotos().size() + "장", Theme.MUTE));
        for (FollowUp f : record.getFollowUps()) {
            Status next = f.getKind().getNextStatus();
            Color color = next == null ? Theme.MUTE : Theme.statusColor(next);
            String text = f.getMemo().isEmpty() ? "" : f.getMemo();
            if (!f.getPhotoPaths().isEmpty()) text += (text.isEmpty() ? "" : " · ") + "사진 " + f.getPhotoPaths().size() + "장";
            col.add(timelineRow(f.getDate(), f.getKind().getLabel(), text, color));
        }
        col.add(Theme.muted("변화가 생기거나 수리가 끝나면 '후속 기록 추가'로 이어서 남겨 주세요."));
        return col;
    }

    private JComponent timelineRow(LocalDate date, String kind, String text, Color color) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        JLabel d = Theme.muted(date.toString());
        d.setPreferredSize(new Dimension(90, d.getPreferredSize().height));
        row.add(d, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        right.setOpaque(false);
        right.add(Theme.label("● " + kind, Font.BOLD, 14, color));
        if (!text.isEmpty()) right.add(Theme.body(text));
        row.add(right, BorderLayout.CENTER);
        return row;
    }

    private static JComponent bullet(String text) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        JLabel dot = Theme.label("–", Font.BOLD, 14, Theme.ACCENT);
        dot.setVerticalAlignment(SwingConstants.TOP);
        row.add(dot, BorderLayout.WEST);
        row.add(Theme.wrap(text, 400, 14, Theme.INK), BorderLayout.CENTER);
        return row;
    }

    // ------------------------------------------------------------------
    // 메시지
    // ------------------------------------------------------------------

    private JComponent messageBox() {
        Column col = new Column(10);

        JTextField room = new JTextField(settings.getRoomName(), 10);
        room.setToolTipText("예: 302호. 인사말에 들어가요.");
        room.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                settings.setRoomName(room.getText());
                regenerate();
            }
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
        });
        JPanel roomRow = new JPanel(new BorderLayout(10, 0));
        roomRow.setOpaque(false);
        roomRow.add(Theme.muted("방 이름"), BorderLayout.WEST);
        roomRow.add(room, BorderLayout.CENTER);
        col.add(roomRow);

        List<Option> styles = List.of(Option.of("SHORT", "짧게"), Option.of("DETAILED", "자세히"));
        col.add(new ChipGroup(styles, false, false, List.of(style.name()), 2, values -> {
            if (!values.isEmpty()) style = MessageGenerator.Style.valueOf(values.get(0));
            regenerate();
        }));

        message.setRows(14);
        col.add(new JScrollPane(message) {{
            setBorder(BorderFactory.createEmptyBorder());
        }});
        col.add(Theme.muted("보내기 전에 직접 고쳐 써도 돼요. 원인이나 책임은 단정하지 않았어요."));

        FlatButton copy = FlatButton.primary("메시지 복사");
        copy.addActionListener(e -> copyMessage());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(copy);
        col.add(buttons);

        regenerate();
        return col;
    }

    private void regenerate() {
        message.setText(new MessageGenerator(settings.getRoomName(), style).export(record));
        message.setCaretPosition(0);
    }

    private void copyMessage() {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(message.getText()), null);
        if (record.getStatus() != Status.RECORDED) {
            JOptionPane.showMessageDialog(this, "메시지를 복사했어요.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "메시지를 복사했어요.\n집주인에게 보냈다면 '전달함'으로 기록해 둘까요?",
                "복사 완료", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            saveFollowUp(new FollowUp(LocalDate.now(), FollowUpKind.SENT, "메시지 전달"));
        }
    }

    // ------------------------------------------------------------------
    // 후속 기록·삭제
    // ------------------------------------------------------------------

    private void addFollowUp() {
        FollowUpDialog dialog = new FollowUpDialog(app, repo, record);
        dialog.setVisible(true); // 창을 닫을 때까지 기다린다
        if (dialog.isSaved()) app.showDetail(record);
    }

    private void saveFollowUp(FollowUp f) {
        try {
            record.addFollowUp(f);
            repo.save(record);
            app.showDetail(record);
        } catch (InvalidInputException e) {
            app.warn(e.getMessage());
        } catch (IOException e) {
            app.error("기록을 저장하지 못했어요.", e);
        }
    }

    private void savePdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("PDF 보고서 저장");
        chooser.setSelectedFile(new File(chooser.getCurrentDirectory(), PdfExporter.defaultFileName(record)));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) file = new File(file.getPath() + ".pdf");
        if (file.exists()) {
            int answer = JOptionPane.showConfirmDialog(this, "같은 이름의 파일이 있어요. 덮어쓸까요?",
                    "PDF 저장", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return;
        }
        try {
            Path saved = new PdfExporter(repo::resolvePhoto, file.toPath()).export(record);
            int open = JOptionPane.showConfirmDialog(this, "PDF를 저장했어요.\n" + saved + "\n\n지금 열어 볼까요?",
                    "PDF 저장 완료", JOptionPane.YES_NO_OPTION);
            if (open == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(saved.toFile());
            }
        } catch (IOException e) {
            app.error("PDF를 만들지 못했어요.", e);
        }
    }

    private void deleteRecord() {
        int answer = JOptionPane.showConfirmDialog(this,
                "이 기록과 사진을 모두 지울까요? 되돌릴 수 없어요.", "기록 삭제",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            repo.delete(record.getId());
            app.showList();
        } catch (IOException e) {
            app.error("기록을 지우지 못했어요.", e);
        }
    }
}
