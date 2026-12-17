package hajalog.ui;

import javax.swing.*;
import java.awt.*;

/** 선택지 하나를 나타내는 둥근 토글 버튼. 고르면 강조색으로 바뀐다. */
public class Chip extends JToggleButton {

    private final String value;

    public Chip(String text, String value) {
        super(text);
        this.value = value;
        setFont(Theme.font(Font.PLAIN, 14));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(Theme.pad(9, 12, 9, 12));
        setHorizontalAlignment(SwingConstants.LEFT);
        addItemListener(e -> updateLook());
        updateLook();
    }

    public String getValue() { return value; }

    private void updateLook() {
        setForeground(isSelected() ? Theme.ACCENT_DARK : Theme.INK);
        setFont(Theme.font(isSelected() ? Font.BOLD : Font.PLAIN, 14));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 1, h = getHeight() - 1, arc = 10;
        g2.setColor(isSelected() ? Theme.ACCENT_SOFT : Theme.CARD);
        g2.fillRoundRect(0, 0, w, h, arc, arc);
        g2.setColor(isSelected() ? Theme.ACCENT : Theme.LINE);
        g2.setStroke(new BasicStroke(isSelected() ? 1.6f : 1f));
        g2.drawRoundRect(0, 0, w, h, arc, arc);
        g2.dispose();
        super.paintComponent(g);
    }
}
