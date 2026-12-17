package hajalog.ui;

import hajalog.model.DefectType;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** ② 하자 유형 선택 화면 */
public class TypePanel extends JPanel {

    public TypePanel(MainFrame app) {
        super(new BorderLayout());
        setBackground(Theme.BG);

        FlatButton back = FlatButton.ghost("← 목록으로");
        back.addActionListener(e -> app.showList());
        add(Theme.topBar(null, "어떤 하자인가요?", "유형을 고르면 필요한 사진과 질문을 안내해 드려요.", back), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 3, 14, 14));
        grid.setOpaque(false);
        for (DefectType type : DefectType.values()) {
            TypeCard card = new TypeCard(type);
            card.addActionListener(e -> app.startNew(type));
            grid.add(card);
        }

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(Theme.pad(28, 28, 28, 28));
        body.add(grid, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
    }

    /** 유형 이름과 한 줄 설명이 들어간 큰 버튼 */
    private static class TypeCard extends JButton {
        private boolean hover;

        TypeCard(DefectType type) {
            setLayout(new BorderLayout(0, 6));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(Theme.pad(22, 22, 22, 22));
            setPreferredSize(new Dimension(220, 118));

            JLabel name = Theme.label(type.getLabel(), Font.BOLD, 18, Theme.INK);
            JLabel blurb = Theme.muted(type.getBlurb());
            add(name, BorderLayout.NORTH);
            add(blurb, BorderLayout.CENTER);
            JLabel go = Theme.label("기록하기 →", Font.BOLD, 13, Theme.ACCENT);
            add(go, BorderLayout.SOUTH);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1, h = getHeight() - 1;
            g2.setColor(hover ? Theme.ACCENT_SOFT : Theme.CARD);
            g2.fillRoundRect(0, 0, w, h, 14, 14);
            g2.setColor(hover ? Theme.ACCENT : Theme.LINE);
            g2.drawRoundRect(0, 0, w, h, 14, 14);
            g2.dispose();
        }
    }
}
