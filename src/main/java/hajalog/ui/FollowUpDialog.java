package hajalog.ui;

import hajalog.model.*;
import hajalog.storage.RecordRepository;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/** 후속 기록(변화·전달·수리 완료·재발)을 추가하는 창 */
public class FollowUpDialog extends JDialog {

    private final MainFrame app;
    private final RecordRepository repo;
    private final DefectRecord record;

    private FollowUpKind kind;
    private File photo;
    private boolean saved;

    private final JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
    private final JTextArea memo = Theme.textArea(3);

    public FollowUpDialog(MainFrame app, RecordRepository repo, DefectRecord record) {
        super(app, "후속 기록 추가", true);
        this.app = app;
        this.repo = repo;
        this.record = record;

        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        dateSpinner.setPreferredSize(new Dimension(150, 34));

        List<Option> kinds = Arrays.stream(FollowUpKind.values()).map(k -> Option.of(k.name(), k.getLabel())).toList();
        ChipGroup kindChips = new ChipGroup(kinds, false, false, List.of(), 4, values ->
                kind = values.isEmpty() ? null : FollowUpKind.valueOf(values.get(0)));

        JLabel photoLabel = Theme.muted("선택한 사진 없음");
        FlatButton choose = FlatButton.secondary("사진 선택 (선택)");
        choose.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("사진 (jpg, png)", "jpg", "jpeg", "png"));
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                photo = chooser.getSelectedFile();
                photoLabel.setText(photo.getName());
            }
        });
        JPanel photoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        photoRow.setOpaque(false);
        photoRow.add(choose);
        photoRow.add(photoLabel);

        JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        dateRow.setOpaque(false);
        dateRow.add(dateSpinner);

        Column form = new Column(10);
        form.add(Theme.h2("무슨 일이 있었나요?"));
        form.add(kindChips);
        form.add(Box.createVerticalStrut(6));
        form.add(Theme.h2("날짜"));
        form.add(dateRow);
        form.add(Box.createVerticalStrut(6));
        form.add(Theme.h2("내용"));
        form.add(memo);
        form.add(Theme.muted("예: 얼룩이 두 배로 번짐 / 기사님 방문해 배관 교체"));
        form.add(Box.createVerticalStrut(6));
        form.add(photoRow);

        FlatButton cancel = FlatButton.secondary("취소");
        cancel.addActionListener(e -> dispose());
        FlatButton ok = FlatButton.primary("저장");
        ok.addActionListener(e -> save());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        buttons.add(cancel);
        buttons.add(ok);

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setBackground(Theme.BG);
        content.setBorder(Theme.pad(22, 24, 18, 24));
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        setSize(560, 520);
        setLocationRelativeTo(app);
    }

    private void save() {
        if (kind == null) {
            app.warn("무슨 일이 있었는지 골라 주세요.");
            return;
        }
        FollowUp followUp = new FollowUp(FormPanel.toLocalDate((Date) dateSpinner.getValue()), kind, memo.getText());
        try {
            if (photo != null) repo.importFollowUpPhoto(record, followUp, photo.toPath());
            record.addFollowUp(followUp);
            repo.save(record);
            saved = true;
            dispose();
        } catch (InvalidInputException e) {
            app.warn(e.getMessage());
        } catch (IOException e) {
            app.error("기록을 저장하지 못했어요.", e);
        }
    }

    public boolean isSaved() { return saved; }
}
