package hajalog.ui;

import hajalog.model.*;
import hajalog.model.types.DefectFactory;
import hajalog.storage.RecordRepository;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * ③ 입력 화면: 장소·발견일·항목·상태·추가 질문·사진·메모.
 * 답이 바뀔 때마다 추가 질문 영역을 다시 그려서, 조건이 붙은 질문(예: 에러 코드)이 나타나거나 사라지게 한다.
 */
public class FormPanel extends JPanel {

    private static File lastDir; // 사진 고를 때 마지막으로 연 폴더

    private final MainFrame app;
    private final RecordRepository repo;
    private final Defect defect;
    private final DefectRecord record;

    private final Column extraArea = new Column(18);
    private final JSpinner dateSpinner;
    private final JTextArea memo = Theme.textArea(3);
    private boolean touched; // 하나라도 입력했는지 (나갈 때 확인용)

    public FormPanel(MainFrame app, RecordRepository repo, DefectType type) {
        super(new BorderLayout());
        this.app = app;
        this.repo = repo;
        this.defect = DefectFactory.create(type);
        this.record = new DefectRecord(defect);
        setBackground(Theme.BG);

        FlatButton back = FlatButton.ghost("← 유형 다시 고르기");
        back.addActionListener(e -> leave());
        add(Theme.topBar(null, type.getLabel() + " 기록하기", "안내에 따라 답하고 사진을 붙여 주세요.", back), BorderLayout.NORTH);

        // 발견한 날
        dateSpinner = new JSpinner(new SpinnerDateModel());
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));
        dateSpinner.setPreferredSize(new Dimension(150, 34));

        Column form = new Column(26);
        form.add(section("어디에서 생겼나요?", null, placeChips()));
        form.add(section("언제 처음 발견했나요?", "정확하지 않으면 대략적인 날짜도 괜찮아요.", left(dateSpinner)));
        form.add(section(defect.getItemLabel(), null, answerChips(Defect.ITEM_Q, defect.getItems(), false, false)));
        form.add(section(defect.getSymptomLabel(), "해당하는 것을 모두 골라 주세요.",
                answerChips(Defect.SYMPTOMS_Q, defect.getSymptoms(), true, false)));
        if (defect.asksUsable()) {
            form.add(section("지금 쓸 수 있나요?", null,
                    answerChips(Defect.USABLE_Q, Defect.USABLE_OPTIONS, false, false)));
        }
        form.add(extraArea);
        form.add(section("사진", "최소 1장은 꼭 붙여 주세요. 사진은 기록 폴더로 복사돼요.", photoRows()));
        form.add(section("메모 (선택)", "집주인에게 전하고 싶은 말이나 상황을 적어 두세요.", memo));
        rebuildExtras();

        JPanel page = new JPanel(new BorderLayout());
        page.setOpaque(false);
        page.setBorder(Theme.pad(24, 28, 32, 28));
        page.add(form, BorderLayout.CENTER);

        // 너무 넓어지지 않게 가운데에 760px 폭으로 둔다
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.NORTH;
        c.weighty = 1;
        center.add(fixedWidth(page, 780), c);
        add(Theme.scroll(center), BorderLayout.CENTER);

        // 아래 버튼 줄
        FlatButton save = FlatButton.primary("저장하고 대응 안내 보기");
        save.addActionListener(e -> save());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottom.setBackground(Theme.BG);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE), Theme.pad(12, 28, 12, 28)));
        FlatButton cancel = FlatButton.secondary("취소");
        cancel.addActionListener(e -> leave());
        bottom.add(cancel);
        bottom.add(save);
        add(bottom, BorderLayout.SOUTH);
    }

    // ------------------------------------------------------------------
    // 입력 영역 만들기
    // ------------------------------------------------------------------

    private JComponent placeChips() {
        List<Option> places = Arrays.stream(Place.values()).map(p -> Option.of(p.name(), p.getLabel())).toList();
        return new ChipGroup(places, false, false, List.of(), 6, values -> {
            defect.setPlace(values.isEmpty() ? null : Place.valueOf(values.get(0)));
            touched = true;
        });
    }

    /** 답변(Answers)과 연결된 선택지 묶음 */
    private JComponent answerChips(String questionId, List<Option> options, boolean multi, boolean allowUnknown) {
        return new ChipGroup(options, multi, allowUnknown, defect.getAnswers().get(questionId), 3, values -> {
            defect.getAnswers().set(questionId, values);
            touched = true;
            rebuildExtras();
        });
    }

    /** 유형별 추가 질문. 답에 따라 보이는 질문이 달라지므로 매번 다시 만든다. */
    private void rebuildExtras() {
        extraArea.removeAll();
        for (Question q : defect.getVisibleQuestions()) {
            JComponent input = switch (q.getType()) {
                case SINGLE -> answerChips(q.getId(), q.getOptions(), false, q.isAllowUnknown());
                case MULTI -> answerChips(q.getId(), q.getOptions(), true, q.isAllowUnknown());
                case SHORT_TEXT -> textInput(q.getId());
            };
            extraArea.add(section(q.getLabel(), q.getType() == QuestionType.MULTI ? "여러 개 골라도 돼요." : null, input));
        }
        // 보이지 않게 된 질문의 답은 지운다 (예: '에러 표시'를 풀면 에러 코드도 지움)
        for (Question q : defect.getQuestions()) {
            if (!q.isVisible(defect.getAnswers())) defect.getAnswers().set(q.getId(), List.of());
        }
        extraArea.revalidate();
        extraArea.repaint();
    }

    private JComponent textInput(String questionId) {
        JTextField field = new JTextField(defect.getAnswers().first(questionId) == null ? "" : defect.getAnswers().first(questionId));
        field.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                defect.getAnswers().set(questionId, field.getText());
                touched = true;
            }
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
        });
        return fixedWidth(field, 360);
    }

    /** 촬영 항목마다 미리보기 + 사진 선택 버튼 */
    private JComponent photoRows() {
        Column rows = new Column(10);
        List<String> items = defect.getRequiredPhotos();
        for (int i = 0; i < items.size(); i++) {
            String item = items.get(i);
            PhotoView preview = new PhotoView(96, 72);
            JLabel name = Theme.label((i + 1) + ". " + item, Font.PLAIN, 14, Theme.INK);
            JLabel state = Theme.muted(i == 0 ? "필수" : "선택");
            FlatButton choose = FlatButton.secondary("사진 선택");
            choose.addActionListener(e -> {
                File file = choosePhoto();
                if (file == null) return;
                try {
                    repo.importPhoto(record, item, file.toPath());
                    preview.show(repo.resolvePhoto(record.getPhotos().get(item)));
                    state.setText("첨부함 · " + file.getName());
                    state.setForeground(new Color(0x2F7D4F));
                    choose.setText("다시 선택");
                    touched = true;
                } catch (InvalidInputException ex) {
                    app.warn(ex.getMessage());
                } catch (IOException ex) {
                    app.error("사진을 복사하지 못했어요.", ex);
                }
            });

            JPanel row = new JPanel(new BorderLayout(14, 0));
            row.setBackground(Theme.CARD);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.LINE), Theme.pad(10, 10, 10, 14)));
            Column text = new Column(4);
            text.add(name);
            text.add(state);
            JPanel textWrap = new JPanel(new GridBagLayout());
            textWrap.setOpaque(false);
            GridBagConstraints c = new GridBagConstraints();
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            textWrap.add(text, c);
            JPanel btnWrap = new JPanel(new GridBagLayout());
            btnWrap.setOpaque(false);
            btnWrap.add(choose);
            row.add(preview, BorderLayout.WEST);
            row.add(textWrap, BorderLayout.CENTER);
            row.add(btnWrap, BorderLayout.EAST);
            rows.add(row);
        }
        return rows;
    }

    private File choosePhoto() {
        JFileChooser chooser = new JFileChooser(lastDir);
        chooser.setDialogTitle("사진 선택");
        chooser.setFileFilter(new FileNameExtensionFilter("사진 (jpg, png)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return null;
        lastDir = chooser.getCurrentDirectory();
        return chooser.getSelectedFile();
    }

    // ------------------------------------------------------------------
    // 저장·나가기
    // ------------------------------------------------------------------

    private void save() {
        defect.setFoundDate(toLocalDate((Date) dateSpinner.getValue()));
        record.setMemo(memo.getText());
        try {
            record.validate();
            repo.save(record);
            app.showDetail(record);
        } catch (InvalidInputException e) {
            app.warn(e.getMessage());
        } catch (IOException e) {
            app.error("기록을 저장하지 못했어요.", e);
        }
    }

    /** 저장하지 않고 나간다. 이미 복사한 사진은 지운다. */
    private void leave() {
        if (touched || !memo.getText().isBlank()) {
            int answer = JOptionPane.showConfirmDialog(this, "입력한 내용을 저장하지 않고 나갈까요?",
                    "나가기", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return;
        }
        try {
            repo.delete(record.getId()); // 저장 전이므로 사진 폴더만 지워진다
        } catch (IOException ignored) {
            // 남은 사진 폴더는 다음에 지워도 된다
        }
        app.showTypes();
    }

    // ------------------------------------------------------------------
    // 배치 도우미
    // ------------------------------------------------------------------

    private static JComponent section(String title, String help, JComponent content) {
        Column col = new Column(8);
        col.add(Theme.h2(title));
        if (help != null) col.add(Theme.muted(help));
        col.add(Box.createVerticalStrut(2));
        col.add(content);
        return col;
    }

    private static JComponent left(JComponent c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.add(c);
        return p;
    }

    /** 가로 폭을 고정한 감싸개 */
    static JComponent fixedWidth(JComponent c, int width) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override public Dimension getPreferredSize() {
                return new Dimension(width, c.getPreferredSize().height);
            }
        };
        p.setOpaque(false);
        p.add(c);
        return width > 400 ? p : left(p);
    }

    static LocalDate toLocalDate(Date d) {
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
