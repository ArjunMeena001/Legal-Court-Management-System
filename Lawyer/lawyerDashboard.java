package Lawyer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import Main.Main;
import Notification.NotificationSystem;
import util.Databaseconnection;

public class lawyerDashboard {
    Scanner scanner = new Scanner(System.in);
    Lawyerdatabase lawyerdatabse = new Lawyerdatabase();
    String lawyerId;

    public void dashBoard(String lawyerID) {
        lawyerId = lawyerID;
        final int MAX_ATTEMPTS = 3;
        int attemptCount = 0;
        String BORDER = "+------------------------------------------------------------+";
        String[] lawyerData = lawyerdatabse.getLawyerInformation(lawyerID);

        displayWelcomeMessage(lawyerData[0], BORDER);

        while (attemptCount <= MAX_ATTEMPTS) {
            displayMenu(BORDER);
            System.out.print("Enter your choice:      [0]exit    ");
            try {
                int choice = scanner.nextInt();
                scanner.nextLine();

                if (choice == 0) {
                    Main m = new Main();
                    m.homepage();
                    break;
                }

                if (!handleChoice(choice, lawyerID)) {
                    attemptCount++;
                    System.out.println(BORDER);
                    System.out.println("Incorrect Choice! Please try again.");
                    System.out.println(BORDER);
                } else {
                    attemptCount = 0;
                }
            } catch (InputMismatchException e) {
                scanner.nextLine();
                attemptCount++;
                System.out.println(BORDER);
                System.out.println("Invalid Input! Please enter a number.");
                System.out.println(BORDER);
            } catch (InterruptedException e) {
                System.out.println(BORDER);
                System.out.println("An error occurred while processing your request: " + e.getMessage());
                System.out.println(BORDER);
            } catch (Exception e) {
                System.out.println(BORDER);
                System.out.println("An unexpected error occurred: " + e.getMessage());
                System.out.println(BORDER);
            }

            if (attemptCount >= MAX_ATTEMPTS) {
                System.out.println(BORDER);
                System.out.println("Too many invalid attempts! Returning to the main menu.");
                System.out.println(BORDER);
                new Main().homepage();
                return;
            }
        }
    }

    private void displayWelcomeMessage(String lawyerName, String border) {
        System.out.println(border);
        System.out.println("| Welcome, " + lawyerName + " |");
        System.out.println(border);
    }

    private void displayMenu(String border) {
        System.out.println(border);
        System.out.println("| 1. View Client Cases                                       |");
        System.out.println("| 2. Update Case Status                                      |");
        System.out.println("| 3. View Case Document / Verify                             |");
        System.out.println("| 4. View Case Evidence                                      |");
        System.out.println("| 5. View Fees Status                                        |");
        System.out.println("| 6. Notifications                                           |");
        System.out.println("| 7. Assign Court Officer                                    |");
        System.out.println("| 8. Logout                                                  |");
        System.out.println(border);
    }

    private boolean handleChoice(int choice, String lawyerID) throws InterruptedException {
        switch (choice) {
            case 1:
                LawyerViewCase(lawyerID);
                return true;
            case 2:
                lawyerUpdateCaseStatus(lawyerID);
                return true;
            case 3:
                new Documentservice().documentViewHandler(lawyerID);
                return true;
            case 4:
                new Documentservice().viewEvidence(lawyerID);
                return true;
            case 5:
                new Feesservice().viewFeesStatus(lawyerID);
                return true;
            case 6:
                notificationHandler();
                return true;
            case 7:
                new AssignCortOfficer().assignedCortofficer(lawyerID);
                return true;
            case 8:
                handleLogout();
                return true;
            default:
                return false;
        }
    }

    private void handleLogout() throws InterruptedException {
        System.out.print("Logging out");
        for (int i = 0; i < 3; i++) {
            Thread.sleep(500);
            System.out.print(".");
        }
        System.out.println("\nLog-Out-Successfully\n");
        System.out.println("+------------------------------------------------------------+");
        new Main().homepage();
    }

    public void notificationHandler() {
        while (true) {
            System.out.println("[1]View Notification    [2]Send upcomeing hearing to client    [0]Exite");
            try {
                int choice = scanner.nextInt();
                if (choice == 0) {
                    return;
                }

                if (choice == 1) {
                    NotificationSystem notificationSystem = new NotificationSystem();
                    notificationSystem.getNotification(lawyerId);
                } else if (choice == 2) {
                    HearingDateService hearingDateService = new HearingDateService();
                    hearingDateService.notifyClientOfHearingDate(lawyerId);

                } else {
                    System.out.println("Inccorect choice ! try again ");
                }

            } catch (Exception e) {
                System.out.println("Invalid Input ! please enter a number");
            }
        }
    }

    public void LawyerViewCase(String lawyerID) {
        try {
            lawyerId = lawyerID;
            List<String[]> caseDataList = lawyerdatabse.ViewCasesDetails(lawyerID);

            if (caseDataList.isEmpty()) {
                System.out.println("+------------------------------------------------------------+");
                System.out.println("No cases found for the lawyer.");
                System.out.println("+------------------------------------------------------------+");
                return;
            } else {
                System.out.println("Cases assigned to Lawyer: " + lawyerID);
                for (String[] caseData : caseDataList) {
                    System.out.println("----------------------------------------");
                    System.out.println("case_id     :  " + caseData[0]);
                    System.out.println("case_title  :  " + caseData[1]);
                    System.out.println("case_type   :  " + caseData[2]);
                    System.out.println("description :  " + caseData[3]);
                    System.out.println("filing_date :  " + caseData[4]);
                    System.out.println("status      :  " + caseData[5]);
                    System.out.println("client_id   :  " + caseData[7]);
                    System.out.println("document    :  " + caseData[10]);
                    System.out.println("----------------------------------------");
                }
            }

        } catch (Exception e) {
            System.out.println("+------------------------------------------------------------+");
            System.out.println("Something went wrong...");
            System.out.println("+------------------------------------------------------------+");
            e.printStackTrace();
        }
    }

    public void lawyerUpdateCaseStatus(String lawyerId) {
        String newStatus = "";
        String clientid;
        int attempts = 0;
        final int MAX_ATTEMPTS = 3;

        while (attempts < MAX_ATTEMPTS) {
            System.out.println("+------------------------------------------------------------+");
            System.out.println("Enter case ID (type 'exit' to quit):");
            String caseID = scanner.nextLine().trim();
            System.out.println("+------------------------------------------------------------+");

            if (caseID.equalsIgnoreCase("exit")) {
                System.out.println("Exiting...");
                return;
            }
            Documentservice d=new Documentservice();
         if (!d.isExitesCaseID(caseID, lawyerId)){
            System.out.println("Case not found or lawyer is not assigned to this case! ");
            break;
            
         }
            String status = getCaseStatus(caseID);
            if (status.equals("Approve")) {
                System.out.println("This case is already approved. No further action is allowed.");
                return;
            }
            if (status.equals("Reject")) {
                System.out.println("This case is already rejected. No further action is allowed.");
                return;

            }

            String Query = "select client_id from cases where case_id=? and lawyer_id=?";
            try (Connection connection = Databaseconnection.getConnection();
                    PreparedStatement preparedStatement = connection.prepareStatement(Query)) {

                preparedStatement.setString(1, caseID);
                preparedStatement.setString(2, lawyerId);

                ResultSet set = preparedStatement.executeQuery();
                if (set.next()) {
                    clientid = set.getString("client_id");
                    NotificationSystem notificationSystem = new NotificationSystem();
                    String clientID = clientid;

                    try {
                        System.out.println("1. Approve   2. Reject   [0] Exit");
                        int choice = scanner.nextInt();
                        scanner.nextLine();

                        if (choice == 0) {
                            System.out.println("Exiting...");
                            return;
                        }

                        if (choice == 1) {
                            newStatus = "Approve";
                            Lawyerdatabase lawyerdatabase = new Lawyerdatabase();
                            if (lawyerdatabase.updateCaseStatus(caseID, newStatus)) {
                                String massage = "Your case (ID: " + caseID + ") approved successfully by lawyer ID: "
                                        + lawyerId + ".";
                                notificationSystem.sendNotification(caseID, lawyerId, "lawyer", clientID, "client",
                                        massage);
                                return;
                            }
                        } else if (choice == 2) {
                            newStatus = "Reject";
                            Lawyerdatabase lawyerdatabase = new Lawyerdatabase();
                            if (lawyerdatabase.updateCaseStatus(caseID, newStatus)) {
                                String massage = "Your case (ID: " + caseID + ") rejected by lawyer ID: " + lawyerId
                                        + ".";
                                notificationSystem.sendNotification(caseID, lawyerId, "lawyer", clientID, "client",
                                        massage);
                                return;
                            }
                        } else {
                            attempts++;
                            System.out.println("+------------------------------------------------------------+");
                            System.out.println("Incorrect choice! Attempts left: " + (MAX_ATTEMPTS - attempts));
                            System.out.println("+------------------------------------------------------------+");
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    attempts++;
                    System.out.println(
                            "+-------------------------------------------------------------------------------------+");
                    System.out.println("Case not found or lawyer is not assigned to this case! Attempts left: "
                            + (MAX_ATTEMPTS - attempts));
                    System.out.println(
                            "+-------------------------------------------------------------------------------------+");
                }

                if (attempts >= MAX_ATTEMPTS) {
                    System.out.println("Maximum attempts reached. Please try again later.");
                    return;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public String documentIsUpload(String caseid) {
        String Query = "select document from cases where case_id=?";
        String DocumentSatus = null;
        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, caseid);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                DocumentSatus = resultSet.getString("document");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return DocumentSatus;
    }

    public String getCaseStatus(String caseId) {
        String status = null;
        String query = "SELECT status FROM cases WHERE case_id = ?";
        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, caseId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    status = resultSet.getString("status");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return status;
    }

}