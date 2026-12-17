package hajalog.ui;

import hajalog.model.Status;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

/** 색·글꼴·자주 쓰는 컴포넌트를 한곳에 모은다 */
public final class Theme {

    private Theme() {}

    public static final Color BG = new Color(0xF6F3EE);
    public static final Color CARD = Color.WHITE;
    public static final Color INK = new Color(0x1E1D1B);
    public static final Color MUTE = new Color(0x6F6A62);
    public static final Color LINE = new Color(0xE2DCD1);
    public static final Color ACCENT = new Color(0xB0472F);
    public static final Color ACCENT_DARK = new Color(0x8E3825);
    public static final Color ACCENT_SOFT = new Color(0xF6E6DF);

    private static final String FONT_NAME = pickFont();

    private static String pickFont() {
        List<String> installed = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String name : List.of("Malgun Gothic", "맑은 고딕", "Apple SD Gothic Neo", "Noto Sans CJK KR", "NanumGothic")) {
            if (installed.contains(name)) return name;
        }
        return Font.DIALOG;
    }

    public static Font font(int style, float size) {
        return new Font(FONT_NAME, style, Math.round(size));
    }

    /** 프로그램 시작 시 한 번 호출: Look and Feel과 기본 글꼴을 맞춘다 */
    public static void install() {
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException ignored) {
            // 기본 Look and Feel 사용
        }
        FontUIResource base = new FontUIResource(font(Font.PLAIN, 14));
        for (Object key : UIManager.getLookAndFeelDefaults().keySet().toArray()) {
            if (key.toString().endsWith(".font")) UIManager.put(key, base);
        }
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", BG);
        UIManager.put("ScrollPane.background", BG);
        UIManager.put("Viewport.background", BG);
        UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        UIManager.put("TextArea.border", BorderFactory.createEmptyBorder(8, 10, 8, 10));
        UIManager.put("ComboBox.background", CARD);
        UIManager.put("ComboBox.selectionBackground", ACCENT_SOFT);
        UIManager.put("ComboBox.selectionForeground", INK);
        UIManager.put("ToolTip.font", new FontUIResource(font(Font.PLAIN, 13)));
    }

    // ------------------------------------------------------------------
    // 글자
    // ------------------------------------------------------------------

    public static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    public static JLabel title(String text) { return label(text, Font.BOLD, 24, INK); }

    public static JLabel h2(String text) { return label(text, Font.BOLD, 16, INK); }

    public static JLabel body(String text) { return label(text, Font.PLAIN, 14, INK); }

    public static JLabel muted(String text) { return label(text, Font.PLAIN, 13, MUTE); }

    /** 폭에 맞춰 줄바꿈되는 글자 */
    public static JLabel wrap(String text, int width, float size, Color color) {
        String html = "<html><div style='width:" + width + "px'>" + escape(text) + "</div></html>";
        return label(html, Font.PLAIN, size, color);
    }

    public static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    // ------------------------------------------------------------------
    // 틀
    // ------------------------------------------------------------------

    public static Border pad(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    /** 흰 바탕에 얇은 선이 있는 카드 */
    public static JPanel card(String heading, JComponent content) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), pad(16, 18, 18, 18)));
        if (heading != null) card.add(h2(heading), BorderLayout.NORTH);
        content.setOpaque(false);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    /** 화면 맨 위 줄: 왼쪽(뒤로 가기 등) · 제목 · 오른쪽 버튼 */
    public static JPanel topBar(JComponent left, String titleText, String subText, JComponent... right) {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(BG);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LINE), pad(18, 28, 16, 28)));

        Column titles = new Column(4);
        if (left != null) titles.addLeft(left);
        titles.add(title(titleText));
        if (subText != null) titles.add(muted(subText));
        bar.add(titles, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        for (JComponent c : right) buttons.add(c);
        JPanel east = new JPanel(new GridBagLayout()); // 버튼을 세로 가운데로
        east.setOpaque(false);
        east.add(buttons);
        bar.add(east, BorderLayout.EAST);
        return bar;
    }

    /** 세로로 스크롤되는 영역 (휠 속도를 높인다) */
    public static JScrollPane scroll(JComponent content) {
        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(18);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getViewport().setBackground(BG);
        return sp;
    }

    public static JTextArea textArea(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(font(Font.PLAIN, 14));
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), pad(8, 10, 8, 10)));
        return area;
    }

    // ------------------------------------------------------------------
    // 상태 색
    // ------------------------------------------------------------------

    public static Color statusColor(Status s) {
        return switch (s) {
            case RECORDED -> new Color(0x6F6A62);
            case REPORTED -> new Color(0xB7791F);
            case DONE -> new Color(0x2F7D4F);
            case RECURRED -> ACCENT;
        };
    }

    /** 둥근 상태 표시 */
    public static JComponent badge(Status s) {
        return new Badge(s.getLabel(), statusColor(s));
    }

    /** 글자 둘레에 둥근 테두리를 그리는 작은 라벨 */
    static class Badge extends JLabel {
        private final Color color;

        Badge(String text, Color color) {
            super(text);
            this.color = color;
            setFont(font(Font.BOLD, 12));
            setForeground(color);
            setBorder(pad(3, 10, 3, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 28));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
