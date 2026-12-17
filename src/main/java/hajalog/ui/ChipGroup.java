package hajalog.ui;

import hajalog.model.Answers;
import hajalog.model.Option;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 선택지 묶음. 하나 고르기(multi=false)와 여러 개 고르기(multi=true)를 모두 처리한다.
 * "모름"을 고르면 다른 선택이 풀리고, 다른 것을 고르면 "모름"이 풀린다.
 * 선택이 바뀔 때마다 고른 값 목록을 onChange로 알려 준다.
 */
public class ChipGroup extends JPanel {

    private final List<Chip> chips = new ArrayList<>();

    public ChipGroup(List<Option> options, boolean multi, boolean allowUnknown,
                     List<String> selected, int columns, Consumer<List<String>> onChange) {
        super(new GridLayout(0, columns, 8, 8));
        setOpaque(false);

        List<Option> all = new ArrayList<>(options);
        if (allowUnknown) all.add(Option.of(Answers.UNKNOWN, "모름"));

        for (Option o : all) {
            Chip chip = new Chip(o.label(), o.value());
            chip.setSelected(selected.contains(o.value()));
            chip.addActionListener(e -> {
                boolean exclusive = !multi || Answers.UNKNOWN.equals(chip.getValue());
                if (chip.isSelected()) {
                    for (Chip other : chips) {
                        if (other == chip) continue;
                        if (exclusive || Answers.UNKNOWN.equals(other.getValue())) other.setSelected(false);
                    }
                }
                onChange.accept(getSelectedValues());
            });
            chips.add(chip);
            add(chip);
        }
    }

    public List<String> getSelectedValues() {
        return chips.stream().filter(AbstractButton::isSelected).map(Chip::getValue).toList();
    }
}
