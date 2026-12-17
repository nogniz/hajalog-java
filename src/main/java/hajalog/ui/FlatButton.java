package hajalog.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** 둥근 모서리의 평평한 버튼 */
public class FlatButton extends JButton {

    public enum Kind { PRIMARY, SECONDARY, GHOST, DANGER }

    private final Kind kind;
    private boolean hover;

    public FlatButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.font(Font.BOLD, 14));
        setForeground(switch (kind) {
            case PRIMARY -> Color.WHITE;
            case DANGER -> Theme.ACCENT;
            case GHOST -> Theme.MUTE;
            case SECONDARY -> Theme.INK;
        });
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(Theme.pad(9, 16, 9, 16));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    public static FlatButton primary(String text) { return new FlatButton(text, Kind.PRIMARY); }
    public static FlatButton secondary(String text) { return new FlatButton(text, Kind.SECONDARY); }
    public static FlatButton ghost(String text) { return new FlatButton(text, Kind.GHOST); }
    public static FlatButton danger(String text) { return new FlatButton(text, Kind.DANGER); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 1, h = getHeight() - 1, arc = 10;
        boolean on = isEnabled();
        switch (kind) {
            case PRIMARY -> {
                g2.setColor(!on ? Theme.LINE : hover ? Theme.ACCENT_DARK : Theme.ACCENT);
                g2.fillRoundRect(0, 0, w, h, arc, arc);
            }
            case SECONDARY, DANGER -> {
                g2.setColor(hover && on ? Theme.ACCENT_SOFT : Theme.CARD);
                g2.fillRoundRect(0, 0, w, h, arc, arc);
                g2.setColor(kind == Kind.DANGER ? Theme.ACCENT : Theme.LINE.darker());
                g2.drawRoundRect(0, 0, w, h, arc, arc);
            }
            case GHOST -> {
                if (hover && on) {
                    g2.setColor(Theme.ACCENT_SOFT);
                    g2.fillRoundRect(0, 0, w, h, arc, arc);
                }
            }
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
