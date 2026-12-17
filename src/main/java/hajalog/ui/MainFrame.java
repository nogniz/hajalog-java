package hajalog.ui;

import hajalog.model.DefectRecord;
import hajalog.model.DefectType;
import hajalog.storage.RecordRepository;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * 프로그램 창. CardLayout으로 네 화면을 바꿔 가며 보여 준다.
 *   목록 → 유형 선택 → 입력(촬영·질문) → 상세(대응 안내·메시지·후속 기록)
 */
public class MainFrame extends JFrame {

    static final String LIST = "list", TYPES = "types", FORM = "form", DETAIL = "detail";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final Map<String, Component> current = new HashMap<>();

    private final RecordRepository repo;
    private final AppSettings settings;
    private final ListPanel listPanel;

    public MainFrame(RecordRepository repo, AppSettings settings) {
        super("하자로그");
        this.repo = repo;
        this.settings = settings;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 760);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);

        listPanel = new ListPanel(this, repo);
        setCard(LIST, listPanel);
        setCard(TYPES, new TypePanel(this));
        setContentPane(root);
        showList();
    }

    public void showList() {
        listPanel.refresh();
        cards.show(root, LIST);
    }

    public void showTypes() {
        cards.show(root, TYPES);
    }

    /** 새 기록 입력 화면 (매번 새로 만든다) */
    public void startNew(DefectType type) {
        setCard(FORM, new FormPanel(this, repo, type));
        cards.show(root, FORM);
    }

    public void showDetail(DefectRecord record) {
        setCard(DETAIL, new DetailPanel(this, repo, settings, record));
        cards.show(root, DETAIL);
    }

    private void setCard(String name, Component panel) {
        Component old = current.put(name, panel);
        if (old != null) root.remove(old);
        root.add(panel, name);
        root.revalidate();
    }

    /** 경고 창 */
    void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "확인해 주세요", JOptionPane.WARNING_MESSAGE);
    }

    void error(String message, Exception e) {
        JOptionPane.showMessageDialog(this, message + "\n(" + e.getMessage() + ")", "오류", JOptionPane.ERROR_MESSAGE);
    }
}
