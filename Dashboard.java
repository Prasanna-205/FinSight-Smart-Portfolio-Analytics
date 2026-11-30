
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class Dashboard extends JFrame {

    private static final Color BG = Color.decode("#0B1220");
    private static final Color CARD = Color.decode("#172337");
    private static final Color BLUE = Color.decode("#60A5FA");
    private static final Color GREEN = Color.decode("#4ADE80");
    private static final Color RED = Color.decode("#F87171");

    private final String url = "jdbc:mysql://localhost:3306/investment_tracker";

    private final String user = "root";
    private final String password = System.getenv("DB_PASSWORD");

    private double invested = 0;
    private double current = 0;

    private final ArrayList<String> symbols = new ArrayList<>();
    private final ArrayList<Double> costs = new ArrayList<>();
    private final ArrayList<Double> values = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "Company", "Symbol", "Quantity",
                    "Buy Price", "Current Price", "Profit/Loss" },
            0) {
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    private final JPanel content = new JPanel(new BorderLayout(20, 20));

    public Dashboard() {

        setTitle("FinSight - Smart Portfolio Analytics");
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);

        JPanel sidebar = new JPanel(new GridLayout(9, 1, 8, 12));
        sidebar.setPreferredSize(new Dimension(210, 750));
        sidebar.setBackground(Color.decode("#111C2E"));
        sidebar.setBorder(
                BorderFactory.createEmptyBorder(25, 15, 25, 15));

        JLabel logo = new JLabel("FinSight");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 30));
        logo.setForeground(BLUE);
        sidebar.add(logo);

        JLabel subtitle = new JLabel("PORTFOLIO INTELLIGENCE");
        subtitle.setForeground(Color.LIGHT_GRAY);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        sidebar.add(subtitle);

        String[] menus = {
                "Overview",
                "My Investments",
                "Add Investment",
                "Analytics",
                "Reports",
                "Settings",
                "Refresh Data"
        };

        for (String menu : menus) {
            JButton button = new JButton(menu);
            button.setBackground(CARD);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setCursor(
                    new Cursor(Cursor.HAND_CURSOR));

            button.addActionListener(e -> {
                switch (menu) {
                    case "Overview":
                    case "Refresh Data":
                        refreshDashboard();
                        break;

                    case "Analytics":
                        new RiskAnalysis();
                        break;

                    case "My Investments":
                        new ManageInvestments();
                        break;
                    case "Add Investment":
                        new AddInvestment();
                        break;

                    case "Reports":
                        new Reports();
                        break;
                    case "Settings":
                        new Settings();
                        break;
                    default:
                        JOptionPane.showMessageDialog(
                                this,
                                menu + " module - Coming soon");
                }
            });

            sidebar.add(button);
        }

        content.setBackground(BG);
        content.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25));

        main.add(sidebar, BorderLayout.WEST);
        main.add(content, BorderLayout.CENTER);

        add(main);
        refreshDashboard();
        setVisible(true);
    }

    private void loadData() {

        invested = 0;
        current = 0;

        symbols.clear();
        costs.clear();
        values.clear();
        model.setRowCount(0);

        String sql = "SELECT * FROM investments";

        try (
                Connection con = DriverManager.getConnection(url, user, password);
                Statement stmt = con.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                String company = rs.getString("company_name");
                String symbol = rs.getString("stock_symbol");
                int qty = rs.getInt("quantity");

                double buy = rs.getDouble("buy_price");
                double price = rs.getDouble("current_price");

                double cost = qty * buy;
                double value = qty * price;
                double profit = value - cost;

                invested += cost;
                current += value;

                symbols.add(symbol);
                costs.add(cost);
                values.add(value);

                model.addRow(new Object[] {
                        company,
                        symbol,
                        qty,
                        String.format("$%.2f", buy),
                        String.format("$%.2f", price),
                        String.format("%+.2f", profit)
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database Error: " + e.getMessage());
        }
    }

    private void refreshDashboard() {

        loadData();
        content.removeAll();

        double profit = current - invested;
        double roi = invested == 0
                ? 0
                : (profit / invested) * 100;

        JLabel heading = new JLabel("Portfolio Overview");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 30));
        heading.setForeground(Color.WHITE);

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 12));
        cards.setOpaque(false);

        cards.add(createCard(
                "Invested Capital",
                String.format("$%,.2f", invested), BLUE));

        cards.add(createCard(
                "Portfolio Value",
                String.format("$%,.2f", current), Color.WHITE));

        cards.add(createCard(
                "Total Profit / Loss",
                String.format("%+,.2f USD", profit),
                profit >= 0 ? GREEN : RED));

        cards.add(createCard(
                "Overall Return",
                String.format("%+.2f%%", roi),
                roi >= 0 ? GREEN : RED));

        JPanel top = new JPanel(new BorderLayout(10, 20));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);

        JPanel charts = new JPanel(new GridLayout(1, 2, 15, 15));
        charts.setOpaque(false);

        charts.add(new PerformanceChart());
        charts.add(new AllocationChart());

        JTable table = new JTable(model);
        table.setBackground(CARD);
        table.setForeground(Color.WHITE);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setGridColor(Color.decode("#334155"));

        table.getTableHeader().setBackground(
                Color.decode("#1E293B"));
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setPreferredSize(new Dimension(800, 180));

        content.add(top, BorderLayout.NORTH);
        content.add(charts, BorderLayout.CENTER);
        content.add(scroll, BorderLayout.SOUTH);

        content.revalidate();
        content.repaint();
    }

    private JPanel createCard(
            String title, String value, Color color) {

        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(CARD);
        card.setPreferredSize(new Dimension(180, 105));

        card.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel label = new JLabel(title);
        label.setForeground(Color.LIGHT_GRAY);

        JLabel amount = new JLabel(value);
        amount.setFont(new Font("Segoe UI", Font.BOLD, 21));
        amount.setForeground(color);

        card.add(label);
        card.add(amount);

        return card;
    }

    class PerformanceChart extends JPanel {

        PerformanceChart() {
            setBackground(CARD);
        }

        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 17));
            g2.drawString("Investment Performance", 20, 30);

            int w = getWidth();
            int h = getHeight();
            int base = h - 55;

            double max = 1;

            for (double v : costs)
                max = Math.max(max, v);
            for (double v : values)
                max = Math.max(max, v);

            int gap = (w - 40) / Math.max(1, symbols.size());
            int bar = Math.max(1, Math.min(35, gap / 3));

            for (int i = 0; i < symbols.size(); i++) {

                int x = 20 + i * gap + gap / 5;

                int b1 = (int) (costs.get(i) / max * Math.max(0, h - 120));

                int b2 = (int) (values.get(i) / max * Math.max(0, h - 120));

                g2.setColor(BLUE);
                g2.fillRoundRect(
                        x, base - b1, bar, b1, 8, 8);

                g2.setColor(GREEN);
                g2.fillRoundRect(
                        x + bar + 4, base - b2, bar, b2, 8, 8);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.drawString(symbols.get(i), x, base + 20);
            }

            g2.setColor(BLUE);
            g2.fillRect(20, h - 20, 10, 10);
            g2.setColor(Color.WHITE);
            g2.drawString("Invested", 35, h - 10);

            g2.setColor(GREEN);
            g2.fillRect(115, h - 20, 10, 10);
            g2.setColor(Color.WHITE);
            g2.drawString("Current Value", 130, h - 10);

            g2.dispose();
        }
    }

    class AllocationChart extends JPanel {

        AllocationChart() {
            setBackground(CARD);
        }

        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 17));
            g2.drawString("Portfolio Allocation", 20, 30);

            Color[] colors = {
                    BLUE, GREEN,
                    Color.decode("#A78BFA"),
                    Color.decode("#FBBF24"),
                    RED
            };

            int size = Math.max(0, Math.min(
                    getHeight() - 90, getWidth() / 2 - 25));

            int x = 20;
            int y = 55;
            int start = 0;

            for (int i = 0; i < values.size(); i++) {

                double percentage = current == 0
                        ? 0
                        : values.get(i) / current;

                int angle = current == 0 ? 0
                        : (i == values.size() - 1
                                ? 360 - start
                                : (int) (percentage * 360));

                g2.setColor(colors[i % colors.length]);
                g2.fillArc(x, y, size, size, start, angle);

                start += angle;

                int lx = x + size + 25;
                int ly = 75 + i * 25;

                g2.fillRect(lx, ly - 10, 12, 12);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));

                g2.drawString(
                        symbols.get(i) + " " +
                                String.format("%.1f%%", percentage * 100),
                        lx + 20, ly);
            }

            g2.setColor(CARD);
            g2.fillOval(
                    x + size / 4,
                    y + size / 4,
                    size / 2,
                    size / 2);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            g2.drawString(
                    String.valueOf(symbols.size()),
                    x + size / 2 - 7,
                    y + size / 2);

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Dashboard::new);
    }
}
