package de.schmiereck.unirule;

import java.util.ArrayList;
import java.util.List;

public class CellularAutomaton {
    private List<Cell> cells;

    public CellularAutomaton(final int size, final int rule) {
        this.cells = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            this.cells.add(new Cell(rule, 0));
        }
        // Set center cell to 1
        this.cells.get(size / 2).setState(1);
    }

    public void nextGeneration() {
        final int cellCount = cells.size();
        final List<Cell> nextCells = new ArrayList<>(cellCount);
        for (int i = 0; i < cellCount; i++) {
            final Cell leftCell = (i == 0) ? this.cells.get(cellCount - 1) : this.cells.get(i - 1);
            final Cell centerCell = this.cells.get(i);
            final Cell rightCell = (i == cellCount - 1) ? this.cells.get(0) : this.cells.get(i + 1);

            final int leftState = leftCell.getState();
            final int centerState = centerCell.getState();
            final int rightState = rightCell.getState();

            final int leftRule = leftCell.getRule();
            final int centerRule = centerCell.getRule();
            final int rightRule = rightCell.getRule();

            final int newRule = this.calcNewRule(leftRule, centerRule, rightRule,
                    leftState, centerState, rightState);

            final int newState = this.calcNewState(centerRule, leftState, centerState, rightState);

            nextCells.add(new Cell(newRule, newState));
        }
        this.cells = nextCells;
    }

    private int calcNewRule(final int leftRule, final int centerRule, final int rightRule,
                            final int leftState, final int centerState, final int rightState) {
        final int config = (leftState << 2) | (centerState << 1) | rightState;
        return (leftRule ^ centerRule ^ rightRule) ^ (1 << config);
    }

    private int calcNewState(final int rule, final int leftState, final int centerState, final int rightState) {
        final int value = (leftState << 2) | (centerState << 1) | rightState;
        return (rule >> value) & 1;
    }

    public List<Cell> getCells() {
        return cells;
    }
}

