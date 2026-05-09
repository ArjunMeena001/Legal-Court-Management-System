package CortOfficer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import util.Databaseconnection;

public class updatedFieldRecords {

    Scanner scanner = new Scanner(System.in);
    // ======================= => Update Status Menu <=  ====================================//

    public void updateStatusMenu() {
        int invalidAttempts = 0;
        final int maxAttempts = 3;

        while (true) {

            System.out.println("\n╔═════════════════════════════════════════════════════════╗");
            System.out.println("║                   Update Status Menu                    ║");
            System.out.println("╠═════════════════════════════════════════════════════════╣");
            System.out.println("║ 1. Update Case Status     ││   2. Update Hearing Date   ║");
            System.out.println("╠─────────────────────────────────────────────────────────╣");
            System.out.println("║ 3. Go Back                                              ║");
            System.out.println("╚═════════════════════════════════════════════════════════╝");
            System.out.print(">> Enter your choice : ");

            String input = scanner.next().trim();

            if (input.equalsIgnoreCase("exit")) {
                System.out.println(">>>  Returning to the previous menu...\n");
                new CourtOfficerDashboard().cortDashboard();
            }

            try {
                int choice = Integer.parseInt(input);

                switch (choice) {
                    case 1:
                        new updatedFieldRecords().updateCaseStatusWithRecord();
                        return;
                    case 2:
                        new updatedFieldRecords().updateHearingDateWithRecord();
                        return;
                    case 3:
                        System.out.println("Returning to the previous menu...\n");
                        new CourtOfficerDashboard().cortDashboard();

                    default:
                        invalidAttempts++;
                        System.out.println(">>>  ERROR : Invalid choice.   -->    Attempt left = "
                                + (maxAttempts - invalidAttempts) + "/" + maxAttempts);
                        break;
                }
            } catch (NumberFormatException e) {
                invalidAttempts++;
                System.out.println(">>>  ERROR : Invalid input.   -->    Attempt left = "
                        + (maxAttempts - invalidAttempts) + "/" + maxAttempts);
            }

            if (invalidAttempts >= maxAttempts) {
                System.out.println("\nToo many invalid attempts. Do you want to:");
                System.out.println("1. Go Back");
                System.out.println("2. Try Again");
                System.out.print("Enter your choice (or type 'exit' to go back): \n");

                input = scanner.next().trim();

                if (input.equalsIgnoreCase("exit")) {
                    System.out.println(">>>  Returning to the previous menu...\n");
                    return;
                }

                try {
                    int retryChoice = Integer.parseInt(input);
                    if (retryChoice == 1) {
                        System.out.println(">>>  Returning to the previous menu...\n");
                        return;
                    } else if (retryChoice == 2) {
                        invalidAttempts = 0;
                        System.out.println("Resetting attempts. You can try again...\n");
                    } else {
                        System.out
                                .println(">>>  ERROR : Invalid choice. Returning to the previous menu by default...\n");
                        return;
                    }
                } catch (NumberFormatException e) {
                    System.out.println(">>>  ERROR : Invalid input. Returning to the previous menu by default...\n");
                    return;
                }
            }
        }
    }

// ========================== -> UPDATE CASE STATUS RECORDS <- ======================//

    public void updateCaseStatusWithRecord() {
        int attempts = 0;
        final int MAX_ATTEMPTS = 3;

        while (attempts < MAX_ATTEMPTS) {
            System.out.print("Enter the Case ID : ");
            String caseIdInput = scanner.next();

            if (caseIdInput.equalsIgnoreCase("exit")) {
                System.out.println(">>>  Returning to the Update Status Menu...\n");
                new updatedFieldRecords().updateStatusMenu();
                return;
            }

            int caseId;
            try {
                caseId = Integer.parseInt(caseIdInput);
            } catch (NumberFormatException e) {
                attempts++;
                int remainingAttempts = MAX_ATTEMPTS - attempts;
                System.out.println(">>>  ERROR : Invalid input! Please enter a numeric Case ID. "
                        + "Attempts left: " + remainingAttempts + " out of " + MAX_ATTEMPTS);
                if (attempts >= MAX_ATTEMPTS) {
                    System.out
                            .println(">>>  ERROR : Maximum attempts reached. Returning to the Update Status Menu...\n");
                    new updatedFieldRecords().updateStatusMenu();
                    return;
                }
                continue;
            }

            if (!new cortOfficerService().isCaseAssignedToOfficer(caseId)) {
                attempts++;
                int remainingAttempts = MAX_ATTEMPTS - attempts;
                System.out.println("This case is not assigned to you. "
                        + "Attempts left: " + remainingAttempts + " out of " + MAX_ATTEMPTS);
                if (attempts >= MAX_ATTEMPTS) {
                    System.out
                            .println(">>>  ERROR : Maximum attempts reached. Returning to the Update Status Menu...\n");
                    new updatedFieldRecords().updateStatusMenu();
                    return;
                }
                continue;
            }

            int statusAttempts = 0;
            while (statusAttempts < MAX_ATTEMPTS) {
                System.out.print(">>>  Enter the new status (reject, in_progress, done): \n");
                String newStatus = scanner.next();
                if (newStatus.equalsIgnoreCase("exit")) {
                    updateStatusMenu();
                }
                if (newStatus.equalsIgnoreCase("reject") ||
                        newStatus.equalsIgnoreCase("in_progress") ||
                        newStatus.equalsIgnoreCase("done")) {
                    if (isStatusSame(caseId, newStatus)) {
                        System.out.println(
                                ">>>  The status is already set to '" + newStatus + "'. No update required...\n");
                        new updatedFieldRecords().updateStatusMenu();
                    }

                    try (Connection connection = Databaseconnection.getConnection()) {
                        String fetchQuery = "SELECT COALESCE(status_by_court, 'Pending') as status_by_court FROM cases WHERE case_id = ?";
                        PreparedStatement fetchStmt = connection.prepareStatement(fetchQuery);
                        fetchStmt.setInt(1, caseId);

                        ResultSet resultSet = fetchStmt.executeQuery();

                        if (resultSet.next()) {
                            String previousStatus = resultSet.getString("status_by_court");

                            String updateQuery = "UPDATE cases SET status_by_court = ? WHERE case_id = ?";
                            PreparedStatement updateStmt = connection.prepareStatement(updateQuery);
                            updateStmt.setString(1, newStatus);
                            updateStmt.setInt(2, caseId);

                            int rowsAffected = updateStmt.executeUpdate();

                            if (rowsAffected > 0) {
                                System.out.println(">>> Case status updated successfully...\n");

                                String insertQuery = """
                                            INSERT INTO case_update_records
                                            (case_id, court_officer_id, updated_field, previous_value, updated_value, remarks)
                                            VALUES (?, ?, ?, ?, ?, ?)
                                        """;

                                PreparedStatement insertStmt = connection.prepareStatement(insertQuery);
                                insertStmt.setInt(1, caseId);
                                insertStmt.setInt(2, Integer.parseInt(CortAuthentication.getOfficerID()));
                                insertStmt.setString(3, "status");
                                insertStmt.setString(4, previousStatus);
                                insertStmt.setString(5, newStatus);
                                insertStmt.setString(6, "Status updated by court officer");

                                insertStmt.executeUpdate();
                                System.out.println(">>>  Update record added to case_update_records...\n");

                                String lawyerID = new cortDocumentService().getLawyerID(String.valueOf(caseId));
                                // String caseIdInput=String.valueOf(caseId);
                                if (lawyerID != null) {
                                    String message = "Status for Case ID >> " + caseId + " has been updated from  >> "
                                            + previousStatus + "   to  >> " + newStatus + " From CourtOfficer ID  >>  "
                                            + CortAuthentication.getOfficerID() + " , Name  > "
                                            + new cortNotifications().getofficerInformation(caseIdInput);
                                    new cortNotifications().sendNotification(String.valueOf(caseId),
                                            CortAuthentication.getOfficerID(), "Court Officer", lawyerID, "Lawyer",
                                            message);
                                    System.out.println(
                                            ">>>  Notification sent to the lawyerID...  >>  " + lawyerID + " \n");
                                    new updatedFieldRecords().updateStatusMenu();
                                } else {
                                    System.out.println(">>>  ERROR : No lawyer found for this case...\n");
                                }
                            } else {
                                System.out.println(">>>  ERROR :   Failed to update case status...\n");
                            }
                        } else {
                            System.out.println(">>>  ERROR : Case not found for the given Case ID...\n");
                        }
                    } catch (SQLException e) {
                        System.err.println(">>>  ERROR : Error updating case status: " + e.getMessage());
                    }
                    return;
                } else {
                    statusAttempts++;
                    int remainingStatusAttempts = MAX_ATTEMPTS - statusAttempts;
                    System.out.println(">>>  ERROR : Invalid status. Please choose 'reject', 'in_progress', or 'done'. "
                            + "Attempts left: " + remainingStatusAttempts + " out of " + MAX_ATTEMPTS);
                    if (statusAttempts >= MAX_ATTEMPTS) {
                        System.out.println(
                                ">>>  ERROR : Maximum attempts reached for entering status. Returning to the Update Status Menu...\n");
                        new updatedFieldRecords().updateStatusMenu();

                    }
                }
            }
        }

        System.out.println(">>>  ERROR : Maximum attempts reached. Returning to the Update Status Menu...\n");
        new updatedFieldRecords().updateStatusMenu();
    }

  
    /*-------------------          verify  status        ----------------------------------- */

    public boolean isStatusSame(int caseId, String newStatus) {
        try (Connection connection = Databaseconnection.getConnection()) {
            String fetchQuery = "SELECT status_by_court FROM cases WHERE case_id = ?";
            PreparedStatement fetchStmt = connection.prepareStatement(fetchQuery);
            fetchStmt.setInt(1, caseId);

            ResultSet resultSet = fetchStmt.executeQuery();

            if (resultSet.next()) {
                String previousStatus = resultSet.getString("status_by_court");

                 
                if ("done".equalsIgnoreCase(previousStatus)) {
                    System.out.println(
                            ">>>  ERROR : The current status is 'done'. This case is already closed and cannot be updated.\n");
                    return true; 
                }

                return previousStatus.equalsIgnoreCase(newStatus);  
            } else {
                System.out.println(">>>  ERROR : Case not found for the given Case ID...\n");
                return false;
            }
        } catch (SQLException e) {
            System.err.println(">>>  ERROR : Error fetching case status: " + e.getMessage());
            return false;
        }
    }

    // =============== -> UPDATE HEARING DATE STATUS RECORDS <- ===============================//
    public void updateHearingDateWithRecord() {
        int maxAttempts = 3;
        int remainingAttempts = maxAttempts;

        while (remainingAttempts > 0) {
            System.out.print("Enter the Case ID: \n");
            String caseid = scanner.nextLine();

            if (caseid.equalsIgnoreCase("exit")) {
                new updatedFieldRecords().updateStatusMenu();
                return;
            }

            int caseId;
            try {
                caseId = Integer.parseInt(caseid);
            } catch (NumberFormatException e) {
                remainingAttempts--;
                System.out.println(">>>  ERROR : Invalid Case ID. Please enter a valid numeric Case ID.");
                System.out.println("Attempts remaining: " + remainingAttempts + "\n");
                if (remainingAttempts == 0) {
                    System.out.println(">>>  ERROR : Maximum attempts reached. Exiting...\n");
                    return;
                }
                continue;
            }

            if (!new cortOfficerService().isCaseAssignedToOfficer(caseId)) {
                remainingAttempts--;
                System.out.println(">>>  ERROR : This case is not assigned to you...");
                System.out.println("Attempts remaining: " + remainingAttempts + "\n");
                if (remainingAttempts == 0) {
                    System.out.println(">>>  ERROR : Maximum attempts reached. Exiting...\n");
                    return;
                }
                continue;
            }

            try (Connection connection = Databaseconnection.getConnection()) {

                String statusQuery = "SELECT status_by_court FROM cases WHERE case_id = ?";
                PreparedStatement statusStmt = connection.prepareStatement(statusQuery);
                statusStmt.setInt(1, caseId);

                ResultSet statusResult = statusStmt.executeQuery();
                if (statusResult.next()) {
                    String caseStatus = statusResult.getString("status_by_court");

                    if ("done".equalsIgnoreCase(caseStatus)) {
                        System.out.println("\n>>>  ERROR : Cannot update hearing date. This case is already closed.");
                        new updatedFieldRecords().updateStatusMenu();
                    }
                } else {
                    System.out.println(">>>  ERROR : Case not found for the given Case ID.");
                    return;
                }

            } catch (SQLException e) {
                System.err.println(">>>  ERROR : Error checking case status: " + e.getMessage());
                return;
            }

            boolean validDateEntered = false;
            while (!validDateEntered && remainingAttempts > 0) {
                System.out.print("Enter the new hearing date (DD-MM-YYYY): ");
                String newHearingDate = scanner.nextLine();
                if (newHearingDate.equalsIgnoreCase("exit")) {
                    updateStatusMenu();
                }
                String formattedDate = formatDateToDatabaseFormat(newHearingDate);
                if (formattedDate != null) {
                    validDateEntered = true;

                    try (Connection connection = Databaseconnection.getConnection()) {
                        String fetchQuery = "SELECT next_hearing_date FROM cases WHERE case_id = ?";
                        PreparedStatement fetchStmt = connection.prepareStatement(fetchQuery);
                        fetchStmt.setInt(1, caseId);

                        ResultSet resultSet = fetchStmt.executeQuery();

                        if (resultSet.next()) {
                            String previousHearingDate = resultSet.getString("next_hearing_date");

                            String updateQuery = "UPDATE cases SET next_hearing_date = ? WHERE case_id = ?";
                            PreparedStatement updateStmt = connection.prepareStatement(updateQuery);
                            updateStmt.setString(1, formattedDate);
                            updateStmt.setInt(2, caseId);

                            int rowsAffected = updateStmt.executeUpdate();

                            if (rowsAffected > 0) {
                                System.out.println(">>> Hearing date updated successfully...\n");

                                String insertQuery = """
                                            INSERT INTO case_update_records
                                            (case_id, court_officer_id, updated_field, previous_value, updated_value, remarks)
                                            VALUES (?, ?, ?, ?, ?, ?)
                                        """;

                                PreparedStatement insertStmt = connection.prepareStatement(insertQuery);
                                insertStmt.setInt(1, caseId);
                                insertStmt.setInt(2, Integer.parseInt(CortAuthentication.getOfficerID()));
                                insertStmt.setString(3, "hearing_date");
                                insertStmt.setString(4, previousHearingDate);
                                insertStmt.setString(5, formattedDate);
                                insertStmt.setString(6, "Hearing date updated by court officer");

                                insertStmt.executeUpdate();
                                System.out.println(">>> Update record added to case_update_records...\n");

                                String lawyerID = new cortDocumentService().getLawyerID(String.valueOf(caseId));
                                String caseIdInput = String.valueOf(caseId);
                                if (lawyerID != null) {
                                    String message = "Hearing date for Case ID " + caseId + " has been updated from "
                                            + previousHearingDate + " to " + formattedDate + " From CourtOfficer ID >>"
                                            + CortAuthentication.getOfficerID() + " , Name  > "
                                            + new cortNotifications().getofficerInformation(caseIdInput);
                                    new cortNotifications().sendNotification(String.valueOf(caseId),
                                            CortAuthentication.getOfficerID(), "Court Officer", lawyerID, "Lawyer",
                                            message);
                                    System.out.println(">>  Notification sent to the lawyer...\n");
                                    new updatedFieldRecords().updateStatusMenu();
                                } else {
                                    System.out.println(">>>  ERROR : No lawyer found for this case.");
                                }
                            } else {
                                System.out.println(">>>  ERROR : Failed to update hearing date.");
                            }
                        } else {
                            System.out.println(">>>  ERROR : Case not found for the given Case ID.");
                        }
                        return;
                    } catch (SQLException e) {
                        System.err.println(">>>  ERROR : Error updating hearing date: " + e.getMessage());
                        return;
                    }
                } else {
                    remainingAttempts--;
                    System.out.println(">>>  ERROR : Invalid date format. Please enter in DD-MM-YYYY format.");
                    System.out.println("Attempts remaining: " + remainingAttempts + "\n");
                    if (remainingAttempts == 0) {
                        System.out.println(">>>  ERROR : Maximum attempts reached. Exiting...");
                        return;
                    }
                }
            }
        }

        System.out.println(">>>  ERROR : All attempts exhausted. Exiting...");
    }

    private String formatDateToDatabaseFormat(String date) {
        try {

            java.time.LocalDate inputDate = java.time.LocalDate.parse(date,
                    java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            java.time.LocalDate currentDate = java.time.LocalDate.now();

            if (inputDate.isBefore(currentDate)) {
                System.out.println(">>>  ERROR : Hearing date cannot be earlier than the current date.");
                return null;
            }

            return inputDate.toString();
        } catch (java.time.format.DateTimeParseException e) {
            // System.out.println(">>> ERROR : Invalid date format. Please enter in
            // DD-MM-YYYY format.");
            return null;
        }
    }

    // ================= -> READ CASE UPDATED RECORDS <- ================================//

    public void readCaseUpdateRecords() {
        int invalidAttempts = 0;
        final int MAX_ATTEMPTS = 3;

        while (true) {
            System.out.println("\nCase Update Records Menu:");
            System.out.println("1. View records for a specific case          ||      3. View Notification Records");
            System.out.println("2. View records for all cases                ||      4. Go Back");
            System.out.print("Enter your choice: \n");

            String input = scanner.next();

            if (input.equalsIgnoreCase("exit")) {
                return;
            }

            int choice = -1;
            try {
                choice = Integer.parseInt(input);

                if (choice == 4) {
                    System.out.println("Returning to the previous menu...");
                    new CourtOfficerDashboard().cortDashboard();
                    return;
                }

                try (Connection connection = Databaseconnection.getConnection()) {
                    String query = null;
                    PreparedStatement statement = null;

                    if (choice == 1) {
                        System.out.print(">>> Enter the Case ID: ");
                        input = scanner.next();
                        if (input.equalsIgnoreCase("exit")) {
                            continue;
                        }

                        int caseId = Integer.parseInt(input);
                        query = "SELECT * FROM case_update_records WHERE case_id = ?";
                        statement = connection.prepareStatement(query);
                        statement.setInt(1, caseId);
                    } else if (choice == 2) {
                        query = "SELECT * FROM case_update_records";
                        statement = connection.prepareStatement(query);
                    } else if (choice == 3) {
                        String officerID = CortAuthentication.getOfficerID();
                       // new updatedFieldRecords().ViewNotificationRecords(String.valueOf(officerID));
                        new cortNotifications().ViewNotification(String.valueOf(officerID));
                        continue;
                    } else {
                        invalidAttempts++;
                        System.out.println(
                                ">>>  ERROR : Invalid choice! Attempts left: " + (MAX_ATTEMPTS - invalidAttempts));
                        if (invalidAttempts >= MAX_ATTEMPTS) {
                            handleMaxAttempts();
                        }
                        continue;
                    }

                    if (statement != null) {
                        ResultSet resultSet = statement.executeQuery();

                        if (!resultSet.isBeforeFirst()) {
                            System.out.println(">>>  ERROR : No records found...");
                        } else {
                            // Headers
                            // "Record ID", "Case ID", "Officer ID", "Updated Status/hearing",
                            // "Previous Status/hearing", "Updated Status/hearing", "Remarks");

                            String[] headers = {
                                    " Record ID ", " Case ID ", " Officer ID ", " Field Status/Hearing ",
                                    " Previous Status/Hearing ", " Updated Status/Hearing ", " Remarks "
                            };

                            int[] columnWidths = new int[headers.length];
                            for (int i = 0; i < headers.length; i++) {
                                columnWidths[i] = headers[i].length();
                            }

                            List<String[]> rows = new ArrayList<>();
                            while (resultSet.next()) {
                                String[] row = {
                                        String.valueOf(resultSet.getInt("record_id")),
                                        String.valueOf(resultSet.getInt("case_id")),
                                        String.valueOf(resultSet.getInt("court_officer_id")),
                                        resultSet.getString("updated_field"),
                                        resultSet.getString("previous_value"),
                                        resultSet.getString("updated_value"),
                                        resultSet.getString("remarks")
                                };

                                rows.add(row);
                                for (int i = 0; i < row.length; i++) {
                                    if (row[i] != null) {
                                        columnWidths[i] = Math.max(columnWidths[i], row[i].length());
                                    }
                                }
                            }

                            StringBuilder formatBuilder = new StringBuilder();
                            for (int width : columnWidths) {
                                formatBuilder.append("| %-").append(width).append("s ");
                            }
                            formatBuilder.append("|\n");
                            String rowFormat = formatBuilder.toString();
                              System.out.printf(rowFormat, (Object[]) headers);

                            for (int width : columnWidths) {
                                System.out.print("+");
                                for (int i = 0; i < width + 2; i++) {
                                    System.out.print("═");
                                }
                            }
                            System.out.println("+");

                            for (String[] row : rows) {
                                System.out.printf(rowFormat, (Object[]) row);
                            }
                        }
                    }
                } catch (SQLException e) {
                    System.err.println(">>>  ERROR :  reading case update records: " + e.getMessage());
                }
            } catch (NumberFormatException e) {
                invalidAttempts++;
                System.out.println(">>>  ERROR : Invalid input! Attempts left: " + (MAX_ATTEMPTS - invalidAttempts));
                if (invalidAttempts >= MAX_ATTEMPTS) {
                    handleMaxAttempts();
                }
            }
        }
    }

    private void handleMaxAttempts() {
        System.out.println(">>>  ERROR : Too many invalid attempts. Do you want to retry or go back?");
        System.out.println("1. Retry");
        System.out.println("2. Go Back");
        System.out.print("Enter your choice: ");

        if (scanner.hasNextInt()) {
            int retryChoice = scanner.nextInt();
            if (retryChoice == 1) {
                System.out.println(">>> Resetting attempts. Please try again.");
            } else if (retryChoice == 2) {
                System.out.println(">>> Returning to the previous menu...");
                return;
            } else {
                System.out.println(">>>  ERROR : Invalid choice! Returning to the previous menu...");
                return;
            }
        } else {
            System.out.println(">>>  ERROR : Invalid input! Returning to the previous menu...");
            scanner.next();
            return;
        }
    }

    // ----------------------- => Notification Of This ID <=  --------------------------------------//

    // public void ViewNotificationRecords(String receive_by_id) {
    //     int count = 0;
    //     String Query = "select message from notifications where receive_by=? ";

    //     try (Connection connection = Databaseconnection.getConnection();
    //             PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
    //         preparedStatement.setString(1, receive_by_id);
    //         ResultSet resultSet = preparedStatement.executeQuery();
    //         if (!resultSet.isBeforeFirst()) {
    //             System.out.println(">>> You Have A No Notifications  !");
    //         }
           
    //         while (resultSet.next()) {
    //             count++;
    //             System.out.println("------------------------------------------------------------");
    //             System.out.println(count + ". " + resultSet.getString("message"));
    //             System.out.println("------------------------------------------------------------");

    //         }

    //     } catch (Exception e) {
    //         e.printStackTrace();
    //     }
    // }
}
