package de.schmiereck.unirule;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RuleStatsPanel extends JPanel {
    private final List<int[]> history;
    private final int rowHeight = 4;
    private final int maxCount;

    public RuleStatsPanel(final int maxCount) {
        this.history = new ArrayList<>();
        this.maxCount = maxCount;
        this.setBackground(Color.LIGHT_GRAY);
    }

    public void addGeneration(final List<Cell> cellList) {
        final int[] countArr = new int[256];
        for (final Cell cell : cellList) {
            countArr[cell.getRule()]++;
        }
        this.history.add(countArr);
        this.revalidate();
        this.repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(this.maxCount + 20, this.history.size() * this.rowHeight);
    }

    @Override
    protected void paintComponent(final Graphics g) {
        super.paintComponent(g);

        for (int y = 1; y < this.history.size(); y++) {
            final int[] prevCounts = this.history.get(y - 1);
            final int[] currCounts = this.history.get(y);

            final int py1 = (y - 1) * this.rowHeight + (this.rowHeight / 2);
            final int py2 = y * this.rowHeight + (this.rowHeight / 2);

            for (int rule = 0; rule < 256; rule++) {
                if (prevCounts[rule] > 0 || currCounts[rule] > 0) {
                    g.setColor(AutomatonPanel.getRuleColor(rule));
                    g.drawLine(prevCounts[rule], py1, currCounts[rule], py2);
                }
            }
        }
    }
}

