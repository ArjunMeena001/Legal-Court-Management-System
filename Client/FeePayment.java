package Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import Notification.NotificationSystem;
import util.Databaseconnection;

public class FeePayment {
    public void processPayment(String clientId) {
        int invalidAttempts = 0;
        try (Scanner scanner = new Scanner(System.in)) {
            try (Connection conn = Databaseconnection.getConnection()) {

                String fetchCasesSql = "SELECT case_id FROM cases WHERE client_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(fetchCasesSql)) {
                    stmt.setString(1, clientId);
                    ResultSet rs = stmt.executeQuery();

                    if (!rs.next()) {
                        System.out.println("No cases found for the provided client ID: " + clientId);
                        return;
                    }

                    System.out.println("The following cases are associated with your account:");
                    do {
                        System.out.println("Case ID: " + rs.getInt("case_id"));
                    } while (rs.next());

                    while (invalidAttempts < 3) {
                        System.out.println("Enter the Case ID for which you want to make a payment: ");
                        int selectedCaseId;
                        try {

                            String input = scanner.nextLine().trim();
                            if (!input.matches("\\d+")) {
                                throw new NumberFormatException();
                            }

                            selectedCaseId = Integer.parseInt(input);

                            String validateCaseSql = "SELECT c.case_id, c.lawyer_id, l.full_name AS lawyer_name, l.fees AS lawyer_fees,"
                                    +
                                    "COALESCE(SUM(f.paid_amount), 0) AS total_paid, "  +
                                    "CASE WHEN COALESCE(SUM(f.paid_amount), 0) >= l.fees THEN 'Paid' ELSE 'Pending' END AS payment_status"
                                    + 
                                    "FROM cases c " +
                                    "JOIN lawyer l ON c.lawyer_id = l.lawyer_id " +
                                    "LEFT JOIN Fees f ON c.case_id = f.case_id " +
                                    "WHERE c.client_id = ? AND c.case_id = ? " +
                                    "GROUP BY c.case_id, c.lawyer_id, l.full_name, l.fees";
                                                                                                                                                     
                            try (PreparedStatement validateStmt = conn.prepareStatement(validateCaseSql)) {
                                validateStmt.setString(1, clientId);
                                validateStmt.setInt(2, selectedCaseId);
                                ResultSet caseRs = validateStmt.executeQuery();

                                if (caseRs.next()) {
                                    String paymentStatus = caseRs.getString("payment_status");
                                    if ("Paid".equalsIgnoreCase(paymentStatus)) {
                                        System.out.println(
                                                "The fee for this case has already been fully paid. Payment Status: Paid");
                                        dashBoard(clientId);  
                                        return;  
                                    }

                                    System.out.println("Case found for Case ID: " + selectedCaseId);
                                    int caseId = caseRs.getInt("case_id");
                                    int lawyerId = caseRs.getInt("lawyer_id");
                                    String lawyerName = caseRs.getString("lawyer_name");
                                    double lawyerFees = caseRs.getDouble("lawyer_fees");
                                    double totalPaid = caseRs.getDouble("total_paid");

                                    System.out.println("Lawyer Name: " + lawyerName);
                                    System.out.println("Lawyer Fees: " + lawyerFees);
                                    System.out.println("Total Paid Amount: " + totalPaid);

                                    // Check if the full payment is already done
                                    double remainingDue = lawyerFees - totalPaid;
                                    System.out.println("Remaining Due Amount: " + remainingDue);

                                    System.out.println("Enter the amount you want to pay: ");
                                    double paymentAmount;
                                    try {
                                        paymentAmount = Double.parseDouble(scanner.nextLine().trim());
                                        if (paymentAmount <= 0 || paymentAmount > remainingDue) {
                                            System.out.println(
                                                    "Invalid payment amount. Please enter an amount between 1 and "
                                                            + remainingDue);
                                            processPayment(caseId, lawyerId, clientId, remainingDue);

                                        }
                                    } catch (NumberFormatException e) {
                                        System.out.println("Invalid payment amount. Please enter a valid number.");
                                        return;
                                    }

                                    String checkFeesRecordSql = "SELECT fees_id, paid_amount FROM Fees WHERE case_id = ?";
                                    try (PreparedStatement checkStmt = conn.prepareStatement(checkFeesRecordSql)) {
                                        checkStmt.setInt(1, caseId);
                                        ResultSet feesRs = checkStmt.executeQuery();

                                        if (feesRs.next()) {
                                            // Record exists, update the existing row
                                            int feesId = feesRs.getInt("fees_id");
                                            double existingPaidAmount = feesRs.getDouble("paid_amount");
                                            double newTotalPaid = existingPaidAmount + paymentAmount;
                                            String newPaymentStatus = newTotalPaid >= lawyerFees ? "Paid" : "Pending";

                                            String updatePaymentSql = "UPDATE Fees SET paid_amount = ?, payment_status = ?, updated_at = NOW() WHERE fees_id = ?";
                                            try (PreparedStatement updateStmt = conn
                                                    .prepareStatement(updatePaymentSql)) {
                                                updateStmt.setDouble(1, newTotalPaid);
                                                updateStmt.setString(2, newPaymentStatus);
                                                updateStmt.setInt(3, feesId);

                                                int rowsUpdated = updateStmt.executeUpdate();
                                                if (rowsUpdated > 0) {
                                                    System.out.println("Payment updated successfully.");
                                                    System.out.println("Payment Status: " + newPaymentStatus);
                                                    System.out.println(
                                                            "Remaining Due Amount: " + (remainingDue - paymentAmount));

                                                    System.out.println("Notification sent successfully.");
                                                    dashBoard(clientId); // Redirect to dashboard
                                                }
                                            }
                                        } else {
                                            // No record exists, insert a new row
                                            String insertPaymentSql = "INSERT INTO Fees (case_id, client_id, lawyer_id, paid_amount, payment_status, created_at, updated_at) "
                                                    +
                                                    "VALUES (?, ?, ?, ?, ?, NOW(), NOW())";

                                            try (PreparedStatement insertStmt = conn
                                                    .prepareStatement(insertPaymentSql)) {
                                                String newPaymentStatus = remainingDue - paymentAmount <= 0 ? "Paid"
                                                        : "Pending";

                                                insertStmt.setInt(1, caseId);
                                                insertStmt.setString(2, clientId);
                                                insertStmt.setInt(3, lawyerId);
                                                insertStmt.setDouble(4, paymentAmount);
                                                insertStmt.setString(5, newPaymentStatus);

                                                int rowsInserted = insertStmt.executeUpdate();
                                                if (rowsInserted > 0) {
                                                    System.out.println("Payment processed successfully.");
                                                    System.out.println("Payment Status: " + newPaymentStatus);
                                                    System.out.println(
                                                            "Remaining Due Amount: " + (remainingDue - paymentAmount));

                                                    System.out.println("Notification sent successfully.");
                                                    dashBoard(clientId);
                                                }
                                            }
                                        }
                                    }
                                    return;
                                } else {
                                    System.out.println(
                                            "The entered Case ID does not belong to your account. Please try again.");
                                    invalidAttempts++;
                                }
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid input! Please enter a valid numeric Case ID.");
                            invalidAttempts++;
                        }
                         
                        if (invalidAttempts >= 3) {
                            System.out.println("Too many invalid attempts. Redirecting to dashboard...");
                            dashBoard(clientId);
                            return;
                        }
                    }
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    public void processPayment(int caseId, int lawyerId, String clientId, double remainingDue) {
        int attempts = 0;
        final int maxAttempts = 3;

        try (Scanner scanner = new Scanner(System.in)) {
            while (attempts < maxAttempts) {
                System.out.println("Do you want to pay the fee for this case (Yes/No)? ");
                String response = scanner.nextLine().trim().toLowerCase();

                if ("yes".equals(response)) {
                    double paidAmount = 0;
                    int paymentAttempts = 0;  
                    final int maxPaymentAttempts = 3;  

                    while (paymentAttempts < maxPaymentAttempts) {  
                        System.out.println("Enter the amount you want to pay: ");
                        String input = scanner.nextLine().trim();

                        try {
                            // New Validation: Prevent leading zeros
                            if (input.startsWith("0") && !input.equals("0")) {
                                System.out.println(
                                        "The payment amount cannot start with leading zeros. Please enter a valid amount.");
                                paymentAttempts++;
                                System.out.println("Attempts remaining: " + (maxPaymentAttempts - paymentAttempts));
                                continue;
                            }

                            paidAmount = Double.parseDouble(input);

                            if (paidAmount > remainingDue) {
                                System.out
                                        .println("The paid amount cannot exceed the remaining due. Please try again.");
                                paymentAttempts++;
                            } else if (paidAmount <= 0) {
                                System.out.println("The paid amount must be greater than zero. Please try again.");
                                paymentAttempts++;
                            } else {
                                break; // Valid amount entered, exit the loop
                            }

                            System.out.println("Attempts remaining: " + (maxPaymentAttempts - paymentAttempts));
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid input. Please enter a valid numeric amount (e.g., 150).\n");
                            paymentAttempts++;
                            System.out.println("Attempts remaining: " + (maxPaymentAttempts - paymentAttempts));
                        }

                        if (paymentAttempts >= maxPaymentAttempts) {
                            System.out.println("Too many invalid payment attempts! Redirecting to the dashboard...");
                            dashBoard(clientId);
                            return; 
                        }
                    }

                    double dueAmount = remainingDue - paidAmount;

                    try {
                        insertPaymentToDatabase(caseId, lawyerId, clientId, remainingDue, paidAmount);
                        System.out.println("Payment processed successfully.");

                        String status = (dueAmount == 0) ? "Paid"
                                : (paidAmount > 0 && paidAmount < remainingDue) ? "Pending" : "Unpaid";

                        System.out.println("Payment Status: " + status);
                        System.out.println("Due Amount: " + dueAmount);

                        // Send notification for payment
                        NotificationSystem notificationSystem = new NotificationSystem();
                        String message = "Payment of " + paidAmount + " has been made for Case ID: " + caseId
                                + ". Remaining due: " + dueAmount;
                        notificationSystem.sendNotification(String.valueOf(caseId), clientId, "Client",
                                String.valueOf(lawyerId), "Lawyer", message);

                        dashBoard(clientId); // Redirect to dashboard after payment
                    } catch (SQLException e) {
                        System.out.println("Error while storing payment data: " + e.getMessage());
                    }
                    return; // Exit the method after successful processing
                } else if ("no".equals(response)) {
                    System.out.println("Payment not processed. Redirecting to dashboard...");
                    dashBoard(clientId); // Redirect to the dashboard
                    return; // Exit the method after redirecting to the dashboard
                } else {
                    attempts++;
                    System.out.println("Invalid response. Please enter 'Yes' or 'No'.");
                    System.out.println("Attempts remaining: " + (maxAttempts - attempts));
                }
            }

             
            System.out.println("Too many invalid attempts! Redirecting to the dashboard...");
            dashBoard(clientId);
        }
    }

    private void insertPaymentToDatabase(int caseId, int lawyerId, String clientId, double totalAmount,
            double paidAmount) throws SQLException {
        // First, delete any existing row for the same case_id in the Fees table
        String deleteSql = "DELETE FROM Fees WHERE case_id = ?";

        try (Connection conn = Databaseconnection.getConnection();
                PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {

            deleteStmt.setInt(1, caseId);
            deleteStmt.executeUpdate();
            System.out.println("Previous payment record deleted for case ID: " + caseId);
        }

        // Now, insert the new payment record
        String insertSql = "INSERT INTO Fees (case_id, lawyer_id, client_id, total_amount, paid_amount, payment_status) "
                +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = Databaseconnection.getConnection();
                PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {

            insertStmt.setInt(1, caseId);
            insertStmt.setInt(2, lawyerId);
            insertStmt.setString(3, clientId);
            insertStmt.setDouble(4, totalAmount);
            insertStmt.setDouble(5, paidAmount);

            String status = (paidAmount == totalAmount) ? "Paid"
                    : (paidAmount > 0 && paidAmount < totalAmount) ? "Pending" : "Unpaid";
            insertStmt.setString(6, status);

            int rowsAffected = insertStmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Fee payment data successfully inserted.");
            }
        }
    }

    public void dashBoard(String clientId) {
        System.out.println("Redirecting to dashboard...");
        System.out.println("_________________________________________________________________");

        Clientservice dashboard = new Clientservice();
        dashboard.dashBoard(clientId);
    }
}
