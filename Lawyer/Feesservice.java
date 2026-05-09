package Lawyer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import util.Databaseconnection;
public class Feesservice {
    Scanner scanner = new Scanner(System.in);

    public void viewFeesStatus(String lawyerID) {
        int Attemt=0;
        while (Attemt<=3) {
            System.out.println("Enter Case ID ");
            try {
                String caseID = scanner.nextLine().trim();
                Documentservice documentservice=new Documentservice();

                if (!documentservice.isExitesCaseID(caseID, lawyerID)) {
                    Attemt++;
                    System.out.println("+------------------------------------------------------------+");
                    System.out.println("Case id not found   this lawyer id!");
                    System.out.println("+------------------------------------------------------------+");
                    break;
                }

                if (caseID.equalsIgnoreCase("exit")) {
                    break;
                }

                if (caseID.isEmpty()) {
                    System.out.println("Case ID cannot be empty! Please enter a valid case ID.");
                    continue;
                }

                if (!caseID.matches("\\d+")) {
                    System.out.println("Invalid Case ID. Please enter a numeric value.");
                    continue;
                }

                String query = "SELECT total_amount, paid_amount, due_amount, payment_status FROM Fees WHERE case_id = ?";
                try (Connection connection = Databaseconnection.getConnection();
                        PreparedStatement preparedStatement = connection.prepareStatement(query)) {

                    preparedStatement.setString(1, caseID);

                    try (ResultSet resultSet = preparedStatement.executeQuery()) {
                        if (resultSet.next()) {
                            double totalAmount = resultSet.getDouble("total_amount");
                            double paidAmount = resultSet.getDouble("paid_amount");
                            double dueAmount = resultSet.getDouble("due_amount");
                            String paymentStatus = resultSet.getString("payment_status");

                            System.out.println("\n=== Fees Status ===");
                            System.out.println("Case ID: " + caseID);
                            System.out.println("Total Amount: " + totalAmount);
                            System.out.println("Paid Amount: " + paidAmount);
                            System.out.println("Due Amount: " + dueAmount);
                            System.out.println("Payment Status: " + paymentStatus);
                            System.out.println("===================\n");
                        } else {
                            System.out.println("No fees record found for Case ID: " + caseID);
                        }
                    }

                } catch (SQLException e) {
                    System.out.println("Error fetching fees status: " + e.getMessage());
                }

            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
            }
        }
    }

}
