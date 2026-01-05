package de.schmiereck.unirule;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CellularAutomaton {
    private List<Cell> cellList;
    private static final Random rnd = new Random();
    public static final int MaxState = 255;
    //public static final int MaxState = 32;

    public CellularAutomaton(final int size, final int rule) {
        this.cellList = new ArrayList<>(size);
        for (int cellPos = 0; cellPos < size; cellPos++) {
            final int usedRule;
            final int usedState;
            if (rule == -1) {
                //usedRule = rnd.nextInt(MaxState + 1);
                usedRule = rnd.nextInt(((cellPos * MaxState) / size) + 1);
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
        for (int cellPos = 0; cellPos < cellCount; cellPos++) {
            final Cell leftCell = (cellPos == 0) ? this.cellList.get(cellCount - 1) : this.cellList.get(cellPos - 1);
            final Cell centerCell = this.cellList.get(cellPos);
            final Cell rightCell = (cellPos == cellCount - 1) ? this.cellList.get(0) : this.cellList.get(cellPos + 1);

            final int leftState = leftCell.getState();
            final int centerState = centerCell.getState();
            final int rightState = rightCell.getState();

            final int leftRule = leftCell.getRule();
            final int centerRule = centerCell.getRule();
            final int rightRule = rightCell.getRule();

            final int newRule = this.calcNewRule(cellPos,
                    leftRule, centerRule, rightRule,
                    leftState, centerState, rightState);

            final int newState = this.calcNewState(centerRule, leftState, centerState, rightState);

            nextCellList.add(new Cell(newRule, newState));
        }
        this.cellList = nextCellList;
    }

    private int calcNewRule(final int cellPos,
                            final int leftRule, final int centerRule, final int rightRule,
                            final int leftState, final int centerState, final int rightState) {
        final int config = (leftState << 2) | (centerState << 1) | rightState;
        return ((leftRule ^ centerRule ^ rightRule) ^ (1 << config))  % (cellPos + 1);
    }

    private int calcNewState(final int rule, final int leftState, final int centerState, final int rightState) {
        final int value = (leftState << 2) | (centerState << 1) | rightState;
        return (rule >> value) & 1;
    }

    public List<Cell> getCellList() {
        return cellList;
    }
}

