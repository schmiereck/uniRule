package de.schmiereck.unirule;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CellularAutomaton {
    private List<Cell> cellList;
    private static final Random rnd = new Random();

    public CellularAutomaton(final int size, final int rule) {
        this.cellList = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            final int usedRule;
            final int usedState;
            if (rule == -1) {
                usedRule = rnd.nextInt(256);
                usedState = rnd.nextInt(2);
            } else {
                usedRule = rule;
                usedState = 0;
            }
            this.cellList.add(new Cell(usedRule, usedState));
        }
        if (rule != -1) {
            // Set center cell to 1
            this.cellList.get(size / 2).setState(1);
        }
    }

    public void nextGeneration() {
        final int cellCount = cellList.size();
        final List<Cell> nextCellList = new ArrayList<>(cellCount);
        for (int i = 0; i < cellCount; i++) {
            final Cell leftCell = (i == 0) ? this.cellList.get(cellCount - 1) : this.cellList.get(i - 1);
            final Cell centerCell = this.cellList.get(i);
            final Cell rightCell = (i == cellCount - 1) ? this.cellList.get(0) : this.cellList.get(i + 1);

            final int leftState = leftCell.getState();
            final int centerState = centerCell.getState();
            final int rightState = rightCell.getState();

            final int leftRule = leftCell.getRule();
            final int centerRule = centerCell.getRule();
            final int rightRule = rightCell.getRule();

            final int newRule = this.calcNewRule(leftRule, centerRule, rightRule,
                    leftState, centerState, rightState);

            final int newState = this.calcNewState(centerRule, leftState, centerState, rightState);

            nextCellList.add(new Cell(newRule, newState));
        }
        this.cellList = nextCellList;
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

    public List<Cell> getCellList() {
        return cellList;
    }
}

