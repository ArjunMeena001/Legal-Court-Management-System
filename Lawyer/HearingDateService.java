package Lawyer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import Notification.NotificationSystem;
import util.Databaseconnection;
public class HearingDateService {
    Scanner scanner = new Scanner(System.in);
    Documentservice documentservice = new Documentservice();

    private static final int MAX_ATTEMPTS = 3;

    public void notifyClientOfHearingDate(String lawyerID) {
        int attempts = 0;

        while (attempts < MAX_ATTEMPTS) {
            System.out.println("Enter Case ID to notify the client (type 'exit' to quit):");
            String caseID = scanner.nextLine().trim();

            if (caseID.equalsIgnoreCase("exit")) {
                System.out.println("Exiting...");
                return;
            }

            if (caseID.isEmpty() || !caseID.matches("\\d+")) {
                attempts++;
                System.out.println("Invalid Case ID. Please enter a valid numeric value. Attempts left: "
                        + (MAX_ATTEMPTS - attempts));
                continue;
            }

            if (!documentservice.isExitesCaseID(caseID, lawyerID)) {
                attempts++;
                System.out.println("Case ID not found! Please try again. Attempts left: " + (MAX_ATTEMPTS - attempts));
                continue;
            }

            String query = "SELECT next_hearing_date, client_id FROM cases WHERE case_id = ?";
            try (Connection connection = Databaseconnection.getConnection();
                    PreparedStatement preparedStatement = connection.prepareStatement(query)) {

                preparedStatement.setString(1, caseID);

                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if (resultSet.next()) {
                        String hearingDate = resultSet.getString("next_hearing_date");
                        String clientID = resultSet.getString("client_id");

                        if (hearingDate == null || hearingDate.isEmpty()) {
                            System.out.println("No hearing date has been assigned for this case yet.");
                            return;
                        }

                        String message = "Hearing date successfully assigned for Case ID: " + caseID +
                                ". Notifying Lawyer ID: " + lawyerID + " to inform Client ID: " + clientID +
                                " about the upcoming Hearing Date: " + hearingDate;

                        NotificationSystem notificationSystem = new NotificationSystem();
                        notificationSystem.sendNotification(caseID, lawyerID, "lawyer", clientID, "client", message);
                        System.out.println(
                                "Upcoming hearing date notification sent successfully to Client ID: " + clientID);
                        return;
                    } else {
                        System.out.println("No case found with Case ID: " + caseID);
                        return;
                    }
                }
            } catch (SQLException e) {
                System.out.println("Error retrieving case details: " + e.getMessage());
                return;
            }
        }

        System.out.println("Maximum attempts reached. Please try again later.");
    }
}
