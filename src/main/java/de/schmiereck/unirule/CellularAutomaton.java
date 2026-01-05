package de.schmiereck.unirule;

import java.util.ArrayList;
import java.util.List;

public class CellularAutomaton {
    private List<Cell> cells;
    private int rule;

    public CellularAutomaton(final int size, final int rule) {
        this.rule = rule;
        this.cells = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            this.cells.add(new Cell(0));
        }
        // Set center cell to 1
        this.cells.get(size / 2).setState(1);
    }

    public void nextGeneration() {
        final int cellCount = cells.size();
        final List<Cell> nextCells = new ArrayList<>(cellCount);
        for (int i = 0; i < cellCount; i++) {
            final int leftState = (i == 0) ? this.cells.get(cellCount - 1).getState() : this.cells.get(i - 1).getState();
            final int centerState = this.cells.get(i).getState();
            final int rightState = (i == cellCount - 1) ? this.cells.get(0).getState() : this.cells.get(i + 1).getState();

            final int newState = this.calculateState(leftState, centerState, rightState);

            nextCells.add(new Cell(newState));
        }
        this.cells = nextCells;
    }

    private int calculateState(final int leftState, final int centerState, final int rightState) {
        final int value = (leftState << 2) | (centerState << 1) | rightState;
        return (rule >> value) & 1;
    }

    public List<Cell> getCells() {
        return cells;
    }
}

