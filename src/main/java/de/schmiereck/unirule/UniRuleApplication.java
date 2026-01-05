package de.schmiereck.unirule;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;

import javax.swing.*;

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
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(818, 640);

        final CellularAutomaton automaton = new CellularAutomaton(200, 30); // Rule 30
        final AutomatonPanel panel = new AutomatonPanel(automaton);
        frame.add(new JScrollPane(panel));

        frame.setVisible(true);

        // Timer for animation
        final Timer timer = new Timer(25, e -> {
            panel.nextStep();
        });
        timer.start();
    }

}
