package de.schmiereck.unirule;

public class Cell {
    private int rule;
    private int state;

    public Cell(final int rule, final int state) {
        this.rule = rule;
        this.state = state;
    }

    public int getState() {
        return this.state;
    }

    public void setState(final int state) {
        this.state = state;
    }

    public int getRule() {
        return this.rule;
    }

    public void setRule(final int rule) {
        this.rule = rule;
    }
}
