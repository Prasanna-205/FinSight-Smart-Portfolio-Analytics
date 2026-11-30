
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.math.BigDecimal;

public class ManageInvestments extends JFrame {

    private final String url =
        "jdbc:mysql://localhost:3306/investment_tracker";

    private final String user = "root";
    private final String password = System.getenv("DB_PASSWORD");

    private final Color BG = Color.decode("#0B1220");
    private final Color CARD = Color.decode("#172337");
    private final Color BLUE = Color.decode("#60A5FA");

    private JTable table;
    private DefaultTableModel model;

    public ManageInvestments() {

        setTitle("FinSight - Manage Investments");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(15, 20));
        main.setBackground(BG);
        main.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel heading = new JLabel("Manage Investments");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
        heading.setForeground(BLUE);

        main.add(heading, BorderLayout.NORTH);

        String[] columns = {
            "ID", "Company", "Symbol", "Quantity",
            "Buy Price", "Current Price", "Purchase Date",
            "Profit/Loss"
        };

        model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(model);
        table.setBackground(CARD);
        table.setForeground(Color.WHITE);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setSelectionBackground(Color.decode("#2563EB"));
        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.getTableHeader().setBackground(
            Color.decode("#1E293B")
        );
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(CARD);

        main.add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(
            FlowLayout.LEFT, 15, 10
        ));
        buttons.setOpaque(false);

        JButton add = createButton(
            "Add Investment", "#2563EB"
        );

        JButton edit = createButton(
            "Edit Investment", "#475569"
        );

        JButton delete = createButton(
            "Delete Investment", "#DC2626"
        );

        JButton refresh = createButton(
            "Refresh Data", "#0891B2"
        );

        add.addActionListener(e -> new AddInvestment());
        edit.addActionListener(e -> editInvestment());
        delete.addActionListener(e -> deleteInvestment());
        refresh.addActionListener(e -> loadData());

        buttons.add(add);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);

        main.add(buttons, BorderLayout.SOUTH);

        add(main);
        loadData();
        setVisible(true);
    }

    private JButton createButton(String text, String color) {

        JButton button = new JButton(text);
        button.setBackground(Color.decode(color));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(170, 42));

        return button;
    }

    private void loadData() {

        String sql = "SELECT *, "
            + "(current_price - buy_price) * quantity "
            + "AS profit FROM investments ORDER BY id";

        try (Connection con = DriverManager.getConnection(
                url, user, password);
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            model.setRowCount(0);

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("company_name"),
                    rs.getString("stock_symbol"),
                    rs.getInt("quantity"),
                    rs.getBigDecimal("buy_price"),
                    rs.getBigDecimal("current_price"),
                    rs.getDate("purchase_date"),
                    rs.getBigDecimal("profit")
                });
            }

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void editInvestment() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showError("Please select an investment.");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        JTextField company = new JTextField(
            model.getValueAt(row, 1).toString()
        );

        JTextField symbol = new JTextField(
            model.getValueAt(row, 2).toString()
        );

        JTextField quantity = new JTextField(
            model.getValueAt(row, 3).toString()
        );

        JTextField buy = new JTextField(
            model.getValueAt(row, 4).toString()
        );

        JTextField current = new JTextField(
            model.getValueAt(row, 5).toString()
        );

        JTextField date = new JTextField(
            model.getValueAt(row, 6).toString()
        );

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));

        form.add(new JLabel("Company Name"));
        form.add(company);

        form.add(new JLabel("Stock Symbol"));
        form.add(symbol);

        form.add(new JLabel("Quantity"));
        form.add(quantity);

        form.add(new JLabel("Buy Price"));
        form.add(buy);

        form.add(new JLabel("Current Price"));
        form.add(current);

        form.add(new JLabel("Purchase Date"));
        form.add(date);

        int result = JOptionPane.showConfirmDialog(
            this, form, "Edit Investment",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String sql = "UPDATE investments SET "
            + "company_name=?, stock_symbol=?, quantity=?, "
            + "buy_price=?, current_price=?, purchase_date=? "
            + "WHERE id=?";

        try {

            int qty = Integer.parseInt(quantity.getText().trim());

            BigDecimal buyValue =
                new BigDecimal(buy.getText().trim());

            BigDecimal currentValue =
                new BigDecimal(current.getText().trim());

            if (company.getText().trim().isEmpty()
                || symbol.getText().trim().isEmpty()
                || qty <= 0
                || buyValue.signum() <= 0
                || currentValue.signum() < 0) {

                throw new IllegalArgumentException(
                    "Enter valid investment details."
                );
            }

            try (Connection con = DriverManager.getConnection(
                    url, user, password);
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, company.getText().trim());
                ps.setString(2, symbol.getText().trim().toUpperCase());
                ps.setInt(3, qty);
                ps.setBigDecimal(4, buyValue);
                ps.setBigDecimal(5, currentValue);
                ps.setDate(6, Date.valueOf(date.getText().trim()));
                ps.setInt(7, id);

                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(
                this, "Investment Updated Successfully!"
            );

            loadData();

        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void deleteInvestment() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showError("Please select an investment.");
            return;
        }

        int id = (int) model.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this investment?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection con = DriverManager.getConnection(
                url, user, password);
             PreparedStatement ps = con.prepareStatement(
                 "DELETE FROM investments WHERE id=?"
             )) {

            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                this, "Investment Deleted Successfully!"
            );

            loadData();

        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
            this, message, "FinSight",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ManageInvestments::new);
    }
}
