package de.schmiereck.unirule;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AutomatonPanel extends JPanel {
    private final CellularAutomaton automaton;
    private final List<List<Integer>> history;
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
        final List<Integer> currentState = new ArrayList<>();
        for (final Cell cell : automaton.getCells()) {
            currentState.add(cell.getState());
        }
        this.history.add(currentState);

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
            final List<Integer> row = this.history.get(y);
            for (int x = 0; x < row.size(); x++) {
                if (row.get(x) == 1) {
                    g.setColor(Color.BLACK);
                    g.fillRect(x * this.cellSize, y * this.cellSize, this.cellSize, this.cellSize);
                }
            }
        }
    }
}
