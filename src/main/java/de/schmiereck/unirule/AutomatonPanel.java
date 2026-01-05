package de.schmiereck.unirule;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class AutomatonPanel extends JPanel {
    private CellularAutomaton automaton;
    private final List<List<Cell>> history;
    private int cellSize = 4;
    private DisplayMode displayMode = DisplayMode.COMBINED;
    private BufferedImage backBuffer;

    public AutomatonPanel(final CellularAutomaton automaton) {
        this.automaton = automaton;
        this.history = new ArrayList<>();
        this.setDoubleBuffered(true);
        this.saveState();
    }

    public void reset(final CellularAutomaton automaton) {
        this.automaton = automaton;
        this.history.clear();
        this.backBuffer = null;
        this.saveState();
        this.revalidate();
        this.repaint();
    }

    public void setDisplayMode(final DisplayMode displayMode) {
        this.displayMode = displayMode;
        this.backBuffer = null;
        this.repaint();
    }

    public void setCellSize(final int cellSize) {
        this.cellSize = cellSize;
        this.backBuffer = null;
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
        final boolean scrolled = this.saveState();
        this.updateBackBuffer(scrolled);
        this.repaint();
    }

    private boolean saveState() {
        this.history.add(new ArrayList<>(this.automaton.getCellList()));
        boolean scrolled = false;

        final int panelHeight = getHeight();
        if (panelHeight > 0) {
            final int maxRows = panelHeight / this.cellSize;
            while (this.history.size() > maxRows) {
                this.history.remove(0);
                scrolled = true;
            }
        }
        return scrolled;
    }

    private void updateBackBuffer(final boolean scrolled) {
        final int w = getWidth();
        final int h = getHeight();
        if (w <= 0 || h <= 0) return;

        if (this.backBuffer == null || this.backBuffer.getWidth() != w || this.backBuffer.getHeight() != h) {
            this.backBuffer = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            final Graphics2D g2 = this.backBuffer.createGraphics();
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, w, h);
            this.drawHistory(g2);
            g2.dispose();
        } else {
            final Graphics2D g2 = this.backBuffer.createGraphics();
            if (scrolled) {
                g2.copyArea(0, this.cellSize, w, h - this.cellSize, 0, -this.cellSize);
            }

            if (!this.history.isEmpty()) {
                final List<Cell> lastRow = this.history.get(this.history.size() - 1);
                final int y = (this.history.size() - 1) * this.cellSize;
                this.drawRow(g2, lastRow, y);
            }
            g2.dispose();
        }
    }

    private void drawHistory(final Graphics2D g) {
        for (int y = 0; y < this.history.size(); y++) {
            final List<Cell> row = this.history.get(y);
            this.drawRow(g, row, y * this.cellSize);
        }
    }

    private void drawRow(final Graphics2D g, final List<Cell> row, final int py) {
        for (int x = 0; x < row.size(); x++) {
            final Cell cell = row.get(x);
            final int px = x * this.cellSize;

            switch (this.displayMode) {
                case RULE_ONLY -> {
                    g.setColor(getRuleColor(cell.getRule()));
                    g.fillRect(px, py, this.cellSize, this.cellSize);
                }
                case STATE_ONLY -> {
                    if (cell.getState() == 1) {
                        g.setColor(Color.BLACK);
                    } else {
                        g.setColor(Color.WHITE);
                    }
                    g.fillRect(px, py, this.cellSize, this.cellSize);
                }
                case COMBINED -> {
                    g.setColor(getRuleColor(cell.getRule()));
                    g.fillRect(px, py, this.cellSize, this.cellSize);
                    if (cell.getState() == 1) {
                        g.setColor(Color.BLACK);
                    } else {
                        g.setColor(Color.WHITE);
                    }
                    g.drawRect(px, py, this.cellSize, this.cellSize);
                }
            }
        }
    }

    @Override
    protected void paintComponent(final Graphics g) {
        super.paintComponent(g);

        if (this.backBuffer == null) {
            this.updateBackBuffer(false);
        }
        if (this.backBuffer != null) {
            g.drawImage(this.backBuffer, 0, 0, null);
        }
    }

    public static Color getRuleColor(final int rule) {
        final float hue = (rule * 0.618033988749895f) % 1.0f;
        return Color.getHSBColor(hue, 1.0f, 1.0f);
    }
}
