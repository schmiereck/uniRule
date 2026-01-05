package de.schmiereck.unirule;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;

import javax.swing.*;
import java.awt.*;

@SpringBootApplication
public class UniRuleApplication {

    public static void main(final String[] args) {
        final SpringApplicationBuilder builder = new SpringApplicationBuilder(UniRuleApplication.class);
        builder.headless(false);
        builder.run(args);
    }

    @Bean
    public CommandLineRunner run() {
        return args -> {
            SwingUtilities.invokeLater(() -> {
                this.createAndShowGUI();
            });
        };
    }

    private void createAndShowGUI() {
        final JFrame frame = new JFrame("1D Cellular Automaton");

        final int cellCount = 256;
        //final int cellCount = 256 * 4;

        final int automatonPanelWidth = cellCount * 4 + 4;
        final int statsPanelWidth = cellCount * 2;

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(automatonPanelWidth + statsPanelWidth, 642);
        frame.setLayout(new BorderLayout());

        //final CellularAutomaton automaton = new CellularAutomaton(cellCount, 30); // Rule 30
        final CellularAutomaton automaton = new CellularAutomaton(cellCount, -1); // Random Rules and States.
        final AutomatonPanel panel = new AutomatonPanel(automaton);
        final JScrollPane automatonScrollPane = new JScrollPane(panel);

        final RuleStatsPanel statsPanel = new RuleStatsPanel(cellCount);
        final JScrollPane statsScrollPane = new JScrollPane(statsPanel);
        statsScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        final JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, automatonScrollPane, statsScrollPane);
        splitPane.setDividerLocation(automatonPanelWidth);

        final JToolBar toolBar = new JToolBar();

        final JButton btnRuleOnly = new JButton("Rule Only");
        btnRuleOnly.addActionListener(e -> panel.setDisplayMode(DisplayMode.RULE_ONLY));

        final JButton btnStateOnly = new JButton("State Only");
        btnStateOnly.addActionListener(e -> panel.setDisplayMode(DisplayMode.STATE_ONLY));

        final JButton btnCombined = new JButton("Combined");
        btnCombined.addActionListener(e -> panel.setDisplayMode(DisplayMode.COMBINED));

        toolBar.add(new JLabel("Display Mode: "));
        toolBar.add(btnRuleOnly);
        toolBar.add(btnStateOnly);
        toolBar.add(btnCombined);

        toolBar.addSeparator();
        toolBar.add(new JLabel("Cell Size: "));

        final JLabel lblCellSize = new JLabel(String.valueOf(panel.getCellSize()));

        final JButton btnDecreaseSize = new JButton("-");
        btnDecreaseSize.addActionListener(e -> {
            final int newSize = panel.getCellSize() - 1;
            if (newSize >= 1) {
                panel.setCellSize(newSize);
                lblCellSize.setText(String.valueOf(newSize));
            }
        });

        final JButton btnIncreaseSize = new JButton("+");
        btnIncreaseSize.addActionListener(e -> {
            final int newSize = panel.getCellSize() + 1;
            if (newSize <= 8) {
                panel.setCellSize(newSize);
                lblCellSize.setText(String.valueOf(newSize));
            }
        });

        toolBar.add(btnDecreaseSize);
        toolBar.add(lblCellSize);
        toolBar.add(btnIncreaseSize);

        toolBar.addSeparator();
        toolBar.add(new JLabel("Size: "));

        final Integer[] sizes = new Integer[8];
        for (int i = 0; i < 8; i++) {
            sizes[i] = 256 * (i + 1);
        }
        final JComboBox<Integer> sizeComboBox = new JComboBox<>(sizes);
        sizeComboBox.setSelectedItem(cellCount);
        sizeComboBox.setMaximumSize(new Dimension(100, 30));
        toolBar.add(sizeComboBox);

        final JButton btnStart = new JButton("Start");
        btnStart.addActionListener(e -> {
            final int newSize = (Integer) sizeComboBox.getSelectedItem();
            final CellularAutomaton newAutomaton = new CellularAutomaton(newSize, -1);
            panel.reset(newAutomaton);
            statsPanel.reset(newSize);

            final int newAutomatonPanelWidth = newSize * panel.getCellSize() + 4;
            splitPane.setDividerLocation(newAutomatonPanelWidth);

            final int newStatsPanelWidth = newSize * 2;
            frame.setSize(newAutomatonPanelWidth + newStatsPanelWidth, 642);
        });
        toolBar.add(btnStart);

        frame.add(toolBar, BorderLayout.NORTH);
        frame.add(splitPane, BorderLayout.CENTER);

        frame.setVisible(true);

        // Timer for animation
        final Timer timer = new Timer(25, e -> {
            panel.nextStep();

            final JScrollBar vertical = statsScrollPane.getVerticalScrollBar();
            final boolean atBottom = (vertical.getValue() + vertical.getVisibleAmount() >= vertical.getMaximum());

            statsPanel.addGeneration(panel.getAutomaton().getCellList());

            if (atBottom) {
                SwingUtilities.invokeLater(() -> vertical.setValue(vertical.getMaximum()));
            }
        });
        timer.start();
    }

}
