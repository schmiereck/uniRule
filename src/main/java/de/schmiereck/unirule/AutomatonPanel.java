package de.schmiereck.unirule;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AutomatonPanel extends JPanel {
    private final CellularAutomaton automaton;
    private final List<List<Cell>> history;
    private final int cellSize = 4;

    public AutomatonPanel(final CellularAutomaton automaton) {
        this.automaton = automaton;
        this.history = new ArrayList<>();
        this.saveState();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(automaton.getCells().size() * this.cellSize, 600);
    }

    public void nextStep() {
        this.automaton.nextGeneration();
        this.saveState();
        this.repaint();
    }

    private void saveState() {
        this.history.add(new ArrayList<>(this.automaton.getCells()));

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

                if (cell.getState() == 1) {
                    g.setColor(Color.BLACK);
                    g.fillRect(px, py, this.cellSize, this.cellSize);
                } else {
                    g.setColor(Color.WHITE);
                    g.fillRect(px, py, this.cellSize, this.cellSize);
                }

                g.setColor(this.getRuleColor(cell.getRule()));
                g.drawRect(px, py, this.cellSize - 1, this.cellSize - 1);
            }
        }
    }

    private Color getRuleColor(final int rule) {
        final float hue = (rule * 0.618033988749895f) % 1.0f;
        return Color.getHSBColor(hue, 1.0f, 1.0f);
    }
}
