package de.schmiereck.unirule;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RuleStatsPanel extends JPanel {
    private final List<int[]> history;
    private final int rowHeight = 4;
    private final int maxCount;

    private boolean drawLine = false;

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

        final int halfRowHeight = + (this.rowHeight / 2);

        for (int y = 1; y < this.history.size(); y++) {
            final int[] prevCounts = this.history.get(y - 1);
            final int[] currCounts = this.history.get(y);

            final int py1 = (y - 1) * this.rowHeight;
            final int py2 = y * this.rowHeight;

            int xStacked = 0;
            int xLastStacked = 0;
            for (int rule = 0; rule < 256; rule++) {
                if (prevCounts[rule] > 0 || currCounts[rule] > 0) {
                    final int x = currCounts[rule] * 2;
                    xStacked += x;
                    g.setColor(AutomatonPanel.getRuleColor(rule));
                    if (this.drawLine) {
                        g.drawLine(prevCounts[rule], py1 + halfRowHeight, xStacked, py2 + halfRowHeight);
                    } else {
                        g.fillRect(xLastStacked, py1, currCounts[rule], this.rowHeight);
                    }
                }
                xLastStacked = xStacked;
            }
        }
    }
}

