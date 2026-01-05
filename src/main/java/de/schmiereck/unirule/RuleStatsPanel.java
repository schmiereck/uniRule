package de.schmiereck.unirule;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RuleStatsPanel extends JPanel {
    private final List<int[]> history;
    private final int rowHeight = 4;
    private int maxCount;

    public RuleStatsPanel(final int maxCount) {
        this.history = new ArrayList<>();
        this.maxCount = maxCount;
        this.setBackground(Color.LIGHT_GRAY);
        this.setDoubleBuffered(true);
    }

    public void reset(final int maxCount) {
        this.maxCount = maxCount;
        this.history.clear();
        this.revalidate();
        this.repaint();
    }

    public void addGeneration(final List<Cell> cellList) {
        final int[] countArr = new int[CellularAutomaton.MaxState + 1];
        for (final Cell cell : cellList) {
            countArr[cell.getRule()]++;
        }
        this.history.add(countArr);
        this.revalidate();
        this.repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(300, this.history.size() * this.rowHeight);
    }

    @Override
    protected void paintComponent(final Graphics g) {
        super.paintComponent(g);

        final Rectangle clipBounds = g.getClipBounds();
        final int startY;
        final int endY;

        if (clipBounds != null) {
            startY = Math.max(0, clipBounds.y / this.rowHeight);
            endY = Math.min(this.history.size(), (clipBounds.y + clipBounds.height) / this.rowHeight + 1);
        } else {
            startY = 0;
            endY = this.history.size();
        }

        final int width = this.getWidth();

        for (int y = startY; y < endY; y++) {
            final int[] currCounts = this.history.get(y);

            final int py = y * this.rowHeight;

            int currentCountSum = 0;
            for (int rule = 0; rule < CellularAutomaton.MaxState; rule++) {
                if (currCounts[rule] > 0) {
                    final int xStart = (currentCountSum * width) / this.maxCount;
                    currentCountSum += currCounts[rule];
                    final int xEnd = (currentCountSum * width) / this.maxCount;
                    final int barWidth = xEnd - xStart;

                    if (barWidth > 0) {
                        g.setColor(AutomatonPanel.getRuleColor(rule));
                        g.fillRect(xStart, py, barWidth, this.rowHeight);
                    }
                }
            }
        }
    }
}
