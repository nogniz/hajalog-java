package hajalog.ui;

import hajalog.model.DefectRecord;
import hajalog.model.DefectType;
import hajalog.model.Status;
import hajalog.storage.RecordRepository;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** ① 기록 목록 (메인) 화면 */
public class ListPanel extends JPanel {

    private static final String ALL = "전체", OPEN = "진행 중";

    private final MainFrame app;
    private final RecordRepository repo;

    private final DefaultListModel<DefectRecord> model = new DefaultListModel<>();
    private final JList<DefectRecord> list = new JList<>(model);
    private final JComboBox<String> statusFilter = new JComboBox<>();
    private final JComboBox<String> typeFilter = new JComboBox<>();
    private final JTextField search = new JTextField(14);
    private final JPanel stats = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    private final JLabel empty = Theme.muted("");
    private final FlatButton sample = FlatButton.secondary("예제 기록 넣어 보기");
    private final CardLayout listCards = new CardLayout();
    private final JPanel listArea = new JPanel(listCards);

    public ListPanel(MainFrame app, RecordRepository repo) {
        super(new BorderLayout());
        this.app = app;
        this.repo = repo;
        setBackground(Theme.BG);

        FlatButton add = FlatButton.primary("+ 새 하자 기록");
        add.addActionListener(e -> app.showTypes());
        add(Theme.topBar(null, "하자로그", "자취방 하자를 기록하고, 대응하고, 증명하세요.", add), BorderLayout.NORTH);

        // 필터 줄
        statusFilter.addItem(ALL);
        statusFilter.addItem(OPEN);
        for (Status s : Status.values()) statusFilter.addItem(s.getLabel());
        typeFilter.addItem(ALL);
        for (DefectType t : DefectType.values()) typeFilter.addItem(t.getLabel());
        statusFilter.addActionListener(e -> refresh());
        typeFilter.addActionListener(e -> refresh());
        search.setToolTipText("위치·항목·메모로 찾기");
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh(); }
        });

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);
        filters.add(Theme.muted("상태"));
        filters.add(statusFilter);
        filters.add(Theme.muted("유형"));
        filters.add(typeFilter);
        filters.add(Theme.muted("검색"));
        filters.add(search);

        stats.setOpaque(false);
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        toolbar.add(stats, BorderLayout.WEST);
        toolbar.add(filters, BorderLayout.EAST);

        // 목록
        list.setCellRenderer(new RecordCell());
        list.setBackground(Theme.BG);
        list.setFixedCellHeight(-1);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openSelected();
            }
        });
        list.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) openSelected();
            }
        });
        sample.addActionListener(e -> addSamples());
        JPanel emptyBox = new JPanel(new GridBagLayout());
        emptyBox.setOpaque(false);
        Column emptyCol = new Column(14);
        emptyCol.add(empty);
        JPanel sampleWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        sampleWrap.setOpaque(false);
        sampleWrap.add(sample);
        emptyCol.add(sampleWrap);
        empty.setHorizontalAlignment(SwingConstants.CENTER);
        emptyBox.add(emptyCol);
        listArea.setOpaque(false);
        listArea.add(Theme.scroll(list), "list");
        listArea.add(emptyBox, "empty");

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(Theme.pad(18, 28, 24, 28));
        body.add(toolbar, BorderLayout.NORTH);
        body.add(listArea, BorderLayout.CENTER);
        body.add(Theme.muted("기록을 두 번 누르면 대응 안내와 집주인 메시지를 볼 수 있어요."), BorderLayout.SOUTH);
        add(body, BorderLayout.CENTER);
    }

    /** 필터·검색 조건으로 목록을 다시 채운다 */
    public void refresh() {
        Predicate<DefectRecord> condition = r -> true;

        String status = (String) statusFilter.getSelectedItem();
        if (OPEN.equals(status)) {
            condition = condition.and(r -> r.getStatus() != Status.DONE);
        } else if (status != null && !ALL.equals(status)) {
            condition = condition.and(r -> r.getStatus().getLabel().equals(status));
        }
        String type = (String) typeFilter.getSelectedItem();
        if (type != null && !ALL.equals(type)) {
            condition = condition.and(r -> r.getDefect().getType().getLabel().equals(type));
        }
        String keyword = search.getText().trim();
        if (!keyword.isEmpty()) {
            List<DefectRecord> matched = repo.search(keyword);
            condition = condition.and(matched::contains);
        }

        model.clear();
        repo.filter(condition).forEach(model::addElement);
        updateStats();

        if (model.isEmpty()) {
            sample.setVisible(repo.findAll().isEmpty());
            empty.setText(repo.findAll().isEmpty()
                    ? "아직 기록이 없어요. 오른쪽 위 '+ 새 하자 기록'으로 시작해 보세요."
                    : "조건에 맞는 기록이 없어요.");
            listCards.show(listArea, "empty");
        } else {
            listCards.show(listArea, "list");
        }
        if (!repo.getLoadErrors().isEmpty()) {
            app.warn("읽지 못한 기록 파일이 있어요:\n" + String.join("\n", repo.getLoadErrors()));
        }
    }

    private void updateStats() {
        stats.removeAll();
        Map<Status, Long> counts = repo.countByStatus();
        stats.add(stat("전체", repo.findAll().size()));
        stats.add(stat("진행 중", repo.findOpen().size()));
        stats.add(stat("수리 완료", counts.getOrDefault(Status.DONE, 0L)));
        stats.add(stat("재발", counts.getOrDefault(Status.RECURRED, 0L)));
        stats.revalidate();
        stats.repaint();
    }

    private JComponent stat(String label, long n) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        p.setBorder(Theme.pad(0, 0, 0, 18));
        p.add(Theme.muted(label));
        p.add(Theme.label(String.valueOf(n), Font.BOLD, 15, Theme.INK));
        return p;
    }

    /** 처음 써 보는 사람을 위해 예제 기록 3건을 만든다 */
    private void addSamples() {
        try {
            SampleData.create(repo);
            refresh();
        } catch (Exception e) {
            app.error("예제 기록을 만들지 못했어요.", e);
        }
    }

    private void openSelected() {
        DefectRecord r = list.getSelectedValue();
        if (r != null) app.showDetail(r);
    }

    /** 목록 한 줄의 모양 */
    private static class RecordCell extends JPanel implements ListCellRenderer<DefectRecord> {
        private final JLabel type = Theme.label("", Font.BOLD, 12, Theme.ACCENT);
        private final JLabel subject = Theme.label("", Font.BOLD, 16, Theme.INK);
        private final JLabel meta = Theme.muted("");
        private final JPanel badgeHolder = new JPanel(new GridBagLayout());
        private final JPanel inner = new JPanel(new BorderLayout(12, 0));

        RecordCell() {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(Theme.pad(0, 0, 8, 0));
            inner.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.LINE), Theme.pad(14, 18, 14, 18)));
            Column text = new Column(3);
            text.add(type);
            text.add(subject);
            text.add(meta);
            badgeHolder.setOpaque(false);
            inner.add(text, BorderLayout.CENTER);
            inner.add(badgeHolder, BorderLayout.EAST);
            add(inner, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends DefectRecord> list, DefectRecord r,
                                                      int index, boolean selected, boolean focus) {
            type.setText(r.getDefect().getType().getLabel());
            subject.setText(r.getDefect().getSubject());
            String photos = "사진 " + r.getPhotoCount() + "장";
            String follow = r.getFollowUps().isEmpty() ? "" : " · 후속 기록 " + r.getFollowUps().size() + "건";
            meta.setText("발견 " + r.getDefect().getFoundDate() + " · " + photos + follow);
            badgeHolder.removeAll();
            badgeHolder.add(Theme.badge(r.getStatus()));
            inner.setBackground(selected ? Theme.ACCENT_SOFT : Theme.CARD);
            return this;
        }
    }
}
