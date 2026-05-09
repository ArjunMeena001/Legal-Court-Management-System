package Lawyer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;
import Notification.NotificationSystem;
import util.Databaseconnection;
public class AssignCortOfficer {
    Scanner scanner = new Scanner(System.in);

    public void assignedCortofficer(String lawyerID) {
        final int maxAttempts = 3;
        int caseIDAttempts = 0;
        int officerIDAttempts = 0;

        while (caseIDAttempts < maxAttempts) {
            System.out.println("Enter case ID:");
            String caseID = scanner.nextLine();
            if (caseID.equalsIgnoreCase("exit")) {
                System.out.println("Returning to the previous menu...");
                return;
            }
            Documentservice d=new Documentservice();
  if (!d.isExitesCaseID(caseID, lawyerID)) {
    System.out.println("Case not found or lawyer is not assigned to this case! ");
    break;
  }

  if (!isAssignCort(caseID)) {
     System.out.println("This case already assigned cort officer!");
     break;
  }
            String caseType = findcaseidBYlawyer(lawyerID, caseID);

            if (caseType != null && !caseType.isEmpty()) {
                viewLaywer(caseType);

                while (officerIDAttempts < maxAttempts) {
                    System.out.println("Enter court officer ID to assign case:       [0] Back");
                    String courtOfficerID = scanner.nextLine();
                    if (courtOfficerID.equals("0")) {
                        System.out.println("Returning to case ID input...");
                        break;
                    }

                    if (cortofficerID(courtOfficerID)) {
                        if (assignCortOfficerUpdate(courtOfficerID, caseID)) {
                            NotificationSystem notificationSystem = new NotificationSystem();
                            System.out.println("Court officer assigned successfully!");
                            String message = "You have been assigned a new case ID: (" + caseID + ") assigned by Lawyer  "
                                    + lawyerID + ".";
                            notificationSystem.sendNotification(caseID, lawyerID, "lawyer", courtOfficerID,
                                    "courtofficer", message);
                            return;
                        } else {
                            System.out.println("Unable to assign court officer. Something went wrong!");
                        }
                    } else {
                        officerIDAttempts++;
                        if (officerIDAttempts < maxAttempts) {
                            System.out.println("Court officer ID not found or incorrect ID! Attempts left: "
                                    + (maxAttempts - officerIDAttempts));
                        } else {
                            System.out.println(
                                    "Maximum attempts for court officer ID reached. Returning to case ID input...");
                            break;
                        }
                    }
                }

            } else {
                caseIDAttempts++;
                if (caseIDAttempts < maxAttempts) {
                    System.out.println("Case ID not found for this lawyer! Attempts left: "
                            + (maxAttempts - caseIDAttempts));
                } else {
                    System.out.println("Maximum  attempts for case ID reached. Exiting...");
                    return;
                }
            }
        }
    }
 
    public boolean isAssignCort(String caseID) {
        String Query = "SELECT case_id FROM cases WHERE case_id = ? AND court_officer_id IS NULL";
    
        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, caseID);
    
            ResultSet set = preparedStatement.executeQuery();
            if (set.next()) {
                return true; 
            }
    
        } catch (Exception e) {
            e.printStackTrace(); 
        }
        return false;
    }
    
/*============       Case Assign to officer ========================================= */

    public boolean assignCortOfficerUpdate(String cortOfficerID, String caseID) {
        String Query = "Update cases set court_officer_id = ? where case_id=?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, cortOfficerID);
            preparedStatement.setString(2, caseID);

            int done = preparedStatement.executeUpdate();
            if (done > 0) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
/*============= get officer info  and ID    ================================ */

    public boolean cortofficerID(String officerID) {
        String Query = "select * from courtofficers where officer_id=?";
        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, officerID);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public String findcaseidBYlawyer(String lawyerID, String caseID) {
        String Query ="select * from cases where lawyer_id=? and case_id=?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {

            preparedStatement.setString(1, lawyerID);
            preparedStatement.setString(2, caseID);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                String caseType = resultSet.getString("case_type");
                return caseType;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void viewLaywer(String Specilization) {
        String Query = "select * from courtofficers where specilization=?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, Specilization);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                /*
                 * officer_id, full_name, designation, contact_number, email, court_name,
                 * assigned_case_id, recated_at, specilization
                 */
                System.out.println("------------------------------------------------------------------------");
                System.out.println("officer_id: " + resultSet.getString("officer_id"));
                System.out.println("full_name: " + resultSet.getString("full_name"));
                System.out.println("designation: " + resultSet.getString("designation"));
                System.out.println("contact_number: " + resultSet.getString("contact_number"));
                System.out.println("court_name: " + resultSet.getString("court_name"));
                System.out.println("specilization: " + resultSet.getString("specilization"));
                System.out.println("------------------------------------------------------------------------");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    } 

}                            
    

