import javax.swing.*;
import java.sql.*;
import java.io.*;

public class Reports {

    public Reports() {

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(
            new File("FinSight_Report.csv")
        );

        if (chooser.showSaveDialog(null)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        String url =
            "jdbc:mysql://localhost:3306/investment_tracker";

        String user = "root";
        String password = System.getenv("DB_PASSWORD");

        try (
            Connection con = DriverManager.getConnection(
                url, user, password
            );
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT * FROM investments"
            );
            PrintWriter writer = new PrintWriter(
                chooser.getSelectedFile()
            )
        ) {

            writer.println(
                "Company,Symbol,Quantity,Buy Price,Current Price,Profit/Loss"
            );

            while (rs.next()) {

                int qty = rs.getInt("quantity");
                double buy = rs.getDouble("buy_price");
                double current = rs.getDouble("current_price");
                double profit = qty * (current - buy);

                writer.println(
                    csv(rs.getString("company_name")) + "," +
                    csv(rs.getString("stock_symbol")) + "," +
                    qty + "," +
                    buy + "," +
                    current + "," +
                    profit
                );
            }

            if (writer.checkError()) {
                throw new IOException("Unable to save report");
            }

            JOptionPane.showMessageDialog(
                null, "Report exported successfully!"
            );

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                null, e.getMessage()
            );
        }
    }

    private String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}