import java.sql.*;

public class Main {
    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/investment_tracker";
        String user = "root";
        String password = System.getenv("DB_PASSWORD");

        try (Connection con = DriverManager.getConnection(url, user, password);
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM investments")) {

            double totalInvestment = 0;
            double totalValue = 0;

            System.out.println("SMART INVESTMENT TRACKER");
            System.out.println("-------------------------");

            while (rs.next()) {

                String company = rs.getString("company_name");
                int quantity = rs.getInt("quantity");
                double buyPrice = rs.getDouble("buy_price");
                double currentPrice = rs.getDouble("current_price");

                double invested = quantity * buyPrice;
                double currentValue = quantity * currentPrice;
                double profit = currentValue - invested;

                totalInvestment += invested;
                totalValue += currentValue;

                System.out.println("Company: " + company);
                System.out.println("Invested: " + invested);
                System.out.println("Current Value: " + currentValue);
                System.out.println("Profit/Loss: " + profit);
                System.out.println("-------------------------");
            }

            System.out.println("Total Investment: " + totalInvestment);
            System.out.println("Portfolio Value: " + totalValue);
            System.out.println("Net Profit/Loss: " + (totalValue - totalInvestment));

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}