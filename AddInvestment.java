
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class AddInvestment extends JFrame {

    JTextField company = new JTextField();
    JTextField symbol = new JTextField();
    JTextField quantity = new JTextField();
    JTextField buyPrice = new JTextField();
    JTextField currentPrice = new JTextField();
    JTextField date = new JTextField(
        LocalDate.now().toString()
    );

    public AddInvestment() {

        setTitle("FinSight - Add Investment");
        setSize(520, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(15, 20));
        panel.setBackground(Color.decode("#0B1220"));
        panel.setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        JLabel title = new JLabel("Add New Investment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(Color.decode("#60A5FA"));

        panel.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(6, 2, 12, 18));
        form.setOpaque(false);

        addField(form, "Company Name", company);
        addField(form, "Stock Symbol", symbol);
        addField(form, "Quantity", quantity);
        addField(form, "Buy Price ($)", buyPrice);
        addField(form, "Current Price ($)", currentPrice);
        addField(form, "Date (YYYY-MM-DD)", date);

        panel.add(form, BorderLayout.CENTER);

        JButton save = new JButton("Save Investment");
        save.setBackground(Color.decode("#2563EB"));
        save.setForeground(Color.WHITE);
        save.setFont(new Font("Segoe UI", Font.BOLD, 16));
        save.setFocusPainted(false);
        save.setPreferredSize(new Dimension(200, 45));

        save.addActionListener(e -> saveInvestment());

        panel.add(save, BorderLayout.SOUTH);

        add(panel);
        setVisible(true);
    }

    private void addField(JPanel panel, String name,
                          JTextField field) {

        JLabel label = new JLabel(name);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        field.setBackground(Color.decode("#1E293B"));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        panel.add(label);
        panel.add(field);
    }

    private void saveInvestment() {

        String url = "jdbc:mysql://localhost:3306/investment_tracker";
        String user = "root";
        String password = System.getenv("DB_PASSWORD");

        String sql = "INSERT INTO investments "
            + "(company_name, stock_symbol, quantity, "
            + "buy_price, current_price, purchase_date) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

        try {

            String name = company.getText().trim();
            String ticker = symbol.getText().trim().toUpperCase();

            int qty = Integer.parseInt(quantity.getText().trim());

            BigDecimal buy = new BigDecimal(buyPrice.getText().trim());
            BigDecimal current = new BigDecimal(currentPrice.getText().trim());

            Date purchaseDate = Date.valueOf(date.getText().trim());

            if (name.isEmpty() || ticker.isEmpty()
                || qty <= 0 || buy.signum() <= 0
                || current.signum() < 0) {

                throw new IllegalArgumentException(
                    "Please enter valid investment details."
                );
            }

            try (Connection con = DriverManager.getConnection(
                    url, user, password);
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, ticker);
                ps.setInt(3, qty);
                ps.setBigDecimal(4, buy);
                ps.setBigDecimal(5, current);
                ps.setDate(6, purchaseDate);

                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                this, "Investment Added Successfully!"
            );

            dispose();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AddInvestment::new);
    }
}
