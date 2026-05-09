package Client;

import java.sql.*;
import util.Databaseconnection;

public class Hearing {

    public void showHearingDetails(String clientID) {
        Connection connection = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            connection = Databaseconnection.getConnection();
            String query = "SELECT filing_date, status, next_hearing_date FROM cases WHERE client_id = ?";
            preparedStatement = connection.prepareStatement(query);
            preparedStatement.setString(1, clientID);
            resultSet = preparedStatement.executeQuery();

            System.out.println("+-------------------------------------------------------------+");
            System.out.println("                  Hearing Details                 ");
            System.out.println("+-------------------------------------------------------------+");
            System.out.printf("| %-20s | %-15s | %-15s |\n", "Filing Date", "Status", "Next Hearing Date ");
            System.out.println("+-------------------------------------------------------------+");

            boolean hasRecords = false;
            while (resultSet.next()) {
                hasRecords = true;
                String filingDate = resultSet.getString("filing_date");
                String status = resultSet.getString("status");
                String nextHearingDate = resultSet.getString("next_hearing_date");
                System.out.printf("| %-20s | %-15s | %-15s |\n", filingDate, status, nextHearingDate);
            }

            if (!hasRecords) {
                System.out.println("| No hearing records found.                      |");
            }

            System.out.println("+-------------------------------------------------+");
        } catch (SQLException e) {
            System.out.println("Error fetching hearing details: " + e.getMessage());
        } finally {
            try {
                if (resultSet != null) resultSet.close();
                if (preparedStatement != null) preparedStatement.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                System.out.println("Error closing database resources: " + e.getMessage());
            }
        }
    }
}
