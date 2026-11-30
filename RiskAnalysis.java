import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RiskAnalysis extends JFrame {

    public RiskAnalysis() {

        setTitle("FinSight - Portfolio Intelligence");
        setSize(750, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTextArea report = new JTextArea();
        report.setEditable(false);
        report.setBackground(Color.decode("#111C2E"));
        report.setForeground(Color.WHITE);
        report.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        report.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        String url =
            "jdbc:mysql://localhost:3306/investment_tracker";

        String user = "root";
        String password = System.getenv("DB_PASSWORD");

        String sql =
            "SELECT stock_symbol, " +
            "SUM(quantity * buy_price) AS invested, " +
            "SUM(quantity * current_price) AS market_value " +
            "FROM investments GROUP BY stock_symbol";

        try (
            Connection con = DriverManager.getConnection(
                url, user, password
            );
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {

            double invested = 0;
            double current = 0;
            double largest = 0;
            double best = -Double.MAX_VALUE;
            double worst = Double.MAX_VALUE;

            String bestStock = "";
            String worstStock = "";
            int count = 0;

            while (rs.next()) {

                String symbol = rs.getString("stock_symbol");

                double cost = rs.getDouble("invested");
                double value = rs.getDouble("market_value");

                invested += cost;
                current += value;
                largest = Math.max(largest, value);
                count++;

                if (cost > 0) {
                    double returns =
                        ((value - cost) / cost) * 100;

                    if (returns > best) {
                        best = returns;
                        bestStock = symbol;
                    }

                    if (returns < worst) {
                        worst = returns;
                        worstStock = symbol;
                    }
                }
            }

            double concentration =
                current > 0 ? largest / current * 100 : 0;

            double overallReturn =
                invested > 0
                ? (current - invested) / invested * 100
                : 0;

            String risk;

            if (count == 0 || current <= 0) {
                risk = "Insufficient data";
            } else if (concentration > 50) {
                risk = "HIGH";
            } else if (concentration > 30) {
                risk = "MODERATE";
            } else {
                risk = "LOW";
            }

            report.setText(
                "FINSIGHT - SMART PORTFOLIO ANALYSIS\n\n" +
                "Total Stocks: " + count + "\n\n" +
                "Invested Capital: $" +
                String.format("%.2f", invested) + "\n\n" +
                "Portfolio Value: $" +
                String.format("%.2f", current) + "\n\n" +
                "Overall Return: " +
                String.format("%.2f", overallReturn) + "%\n\n" +
                "Best Performer: " +
                (bestStock.isEmpty() ? "N/A" :
                bestStock + " (" +
                String.format("%.2f", best) + "%)") + "\n\n" +
                "Worst Performer: " +
                (worstStock.isEmpty() ? "N/A" :
                worstStock + " (" +
                String.format("%.2f", worst) + "%)") + "\n\n" +
                "Largest Stock Allocation: " +
                String.format("%.2f", concentration) + "%\n\n" +
                "Concentration Risk: " + risk + "\n\n" +
                "SMART INSIGHT\n" +
                (risk.equals("HIGH")
                ? "Portfolio is heavily concentrated in one stock."
                : risk.equals("Insufficient data")
                ? "Add investments to analyse your portfolio."
                : "Review diversification across stocks and sectors.")
            );

        } catch (SQLException e) {
            report.setText("Database Error: " + e.getMessage());
        }

        add(new JScrollPane(report));
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(RiskAnalysis::new);
    }
}
