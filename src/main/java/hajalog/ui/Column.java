package hajalog.ui;

import javax.swing.*;
import java.awt.*;

/** 컴포넌트를 위에서 아래로 쌓는 패널. 가로는 꽉 채우고, 남는 세로 공간은 맨 아래에 둔다. */
public class Column extends JPanel {

    private final int gap;
    private int row = 0;
    private final JPanel filler = new JPanel();

    public Column(int gap) {
        super(new GridBagLayout());
        this.gap = gap;
        setOpaque(false);
        filler.setOpaque(false);
        placeFiller();
    }

    @Override
    public Component add(Component comp) {
        remove(filler);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row++;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(row == 1 ? 0 : gap, 0, 0, 0);
        super.add(comp, c);
        placeFiller();
        return comp;
    }

    /** 왼쪽 정렬로 넣고 싶은 작은 컴포넌트용 (가로로 늘이지 않음) */
    public Component addLeft(Component comp) {
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrap.setOpaque(false);
        wrap.add(comp);
        return add(wrap);
    }

    @Override
    public void removeAll() {
        super.removeAll();
        row = 0;
        placeFiller();
    }

    private void placeFiller() {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 10_000;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        super.add(filler, c);
    }
}
