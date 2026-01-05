package de.schmiereck.unirule;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AutomatonPanel extends JPanel {
    private CellularAutomaton automaton;
    private final List<List<Cell>> history;
    private int cellSize = 4;
    private DisplayMode displayMode = DisplayMode.COMBINED;

    public AutomatonPanel(final CellularAutomaton automaton) {
        this.automaton = automaton;
        this.history = new ArrayList<>();
        this.saveState();
    }

    public void reset(final CellularAutomaton automaton) {
        this.automaton = automaton;
        this.history.clear();
        this.saveState();
        this.revalidate();
        this.repaint();
    }

    public void setDisplayMode(final DisplayMode displayMode) {
        this.displayMode = displayMode;
        this.repaint();
    }

    public void setCellSize(final int cellSize) {
        this.cellSize = cellSize;
        this.revalidate();
        this.repaint();
    }

    public int getCellSize() {
        return this.cellSize;
    }

    public CellularAutomaton getAutomaton() {
        return this.automaton;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(automaton.getCellList().size() * this.cellSize, 600);
    }

    public void nextStep() {
        this.automaton.nextGeneration();
        this.saveState();
        this.repaint();
    }

    private void saveState() {
        this.history.add(new ArrayList<>(this.automaton.getCellList()));

        final int panelHeight = getHeight();
        if (panelHeight > 0) {
            final int maxRows = panelHeight / this.cellSize;
            while (this.history.size() > maxRows) {
                this.history.remove(0);
            }
        }
    }

    @Override
    protected void paintComponent(final Graphics g) {
        super.paintComponent(g);

        for (int y = 0; y < this.history.size(); y++) {
            final List<Cell> row = this.history.get(y);
            for (int x = 0; x < row.size(); x++) {
                final Cell cell = row.get(x);
                final int px = x * this.cellSize;
                final int py = y * this.cellSize;

                if (this.displayMode == DisplayMode.STATE_ONLY) {
                    if (cell.getState() == 1) {
                        g.setColor(Color.BLACK);
                    } else {
                        g.setColor(Color.WHITE);
                    }
                    g.fillRect(px, py, this.cellSize, this.cellSize);

                    g.setColor(Color.LIGHT_GRAY);
                    g.drawRect(px, py, this.cellSize - 1, this.cellSize - 1);
                } else {
                    g.setColor(getRuleColor(cell.getRule()));
                    g.fillRect(px, py, this.cellSize, this.cellSize);
                }

                if (this.displayMode == DisplayMode.COMBINED) {
                    if (cell.getState() == 1) {
                        g.setColor(Color.BLACK);
                    } else {
                        g.setColor(Color.WHITE);
                    }
                    g.drawRect(px, py, this.cellSize - 1, this.cellSize - 1);
                } else if (this.displayMode == DisplayMode.RULE_ONLY) {
                    g.setColor(getRuleColor(cell.getRule()).darker());
                    g.drawRect(px, py, this.cellSize - 1, this.cellSize - 1);
                }
            }
        }
    }

    public static Color getRuleColor(final int rule) {
        final float hue = (rule * 0.618033988749895f) % 1.0f;
        return Color.getHSBColor(hue, 1.0f, 1.0f);
    }
}
