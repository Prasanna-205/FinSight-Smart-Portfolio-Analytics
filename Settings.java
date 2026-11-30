import javax.swing.*;
import java.awt.*;

public class Settings extends JFrame {

    public Settings() {

        setTitle("FinSight - Settings");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(6, 1, 10, 10));

        panel.setBackground(Color.decode("#0B1220"));
        panel.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel heading = new JLabel("Application Settings");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 25));
        heading.setForeground(Color.decode("#60A5FA"));

        JLabel name = new JLabel("Application: FinSight");
        JLabel version = new JLabel("Version: 1.0");
        JLabel currency = new JLabel("Currency: USD");

        name.setForeground(Color.WHITE);
        version.setForeground(Color.WHITE);
        currency.setForeground(Color.WHITE);

        JButton close = new JButton("Close Settings");
        close.addActionListener(e -> dispose());

        JButton exit = new JButton("Exit Application");
        exit.addActionListener(e -> System.exit(0));

        panel.add(heading);
        panel.add(name);
        panel.add(version);
        panel.add(currency);
        panel.add(close);
        panel.add(exit);

        add(panel);
        setVisible(true);
    }
}