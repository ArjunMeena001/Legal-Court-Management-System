package Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Scanner;

import Notification.NotificationSystem;
import util.Databaseconnection;
import util.Genratorservice;

public class NewCaseFile {

    String caseTitle;
    private String caseType;
    String caseDescription;
    String[] PartiesInvolved = new String[2];
    String LaywerID;
    String CaseID;
    String clientID;
    Scanner scanner = new Scanner(System.in);

    public void casefile(String ClientID) {
        clientID = ClientID;
        caseTitle(ClientID);
    }

    public void caseTitle(String ID) {
        int attempts = 0;
        final int maxAttempts = 3;
    
        while (attempts < maxAttempts) {
            System.out.println("Enter Case Title:");
            caseTitle = scanner.nextLine().trim();
            System.out.println("_________________________________________________________________\n");
            if (caseTitle.equalsIgnoreCase("Exit")) {
                Clientservice clientservice = new Clientservice();
                clientservice.dashBoard(ID);
                return;
            }
    
            if (caseTitle.isEmpty()) {
                System.out.println("Case title cannot be empty!");
            }
           
            else if (caseTitle.matches(".*\\d.*")) {
                System.out.println("Case title cannot contain numbers!");
            }
           
            else if (caseTitle.matches(".*(invalid|forbidden|banned).*")) {
                System.out.println("Case title cannot contain disallowed words like 'invalid', 'forbidden', or 'banned'!");
            }
        
            else if (caseTitle.matches(".*[^a-zA-Z\\s].*")) {
                System.out.println("Case title can only contain alphabets and spaces!");
            }
          
            else {
                CaseType(ID); 
                return;
            }
    
            attempts++;
            if (attempts >= maxAttempts) {
                System.out.println("Too many invalid attempts. Redirecting to the dashboard...");
                new Clientservice().dashBoard(ID); 
                return;
            }
        }
    }
    
    
    public void CaseType(String ID) {
        String[] caselist = {"Civil Law", "Criminal Law", "Family Law", "Consumer Law", "Environmental Law"};
        int attempts = 0; // Tracks invalid attempts
        final int maxAttempts = 3; // Maximum allowed attempts
    
        while (attempts < maxAttempts) {
            System.out.println("Select Case Type:");
            System.out.println("[1] Civil   [2] Criminal   [3] Family   [4] Consumer   [5] Environmental");
            System.out.print("Enter your choice (1-5): ");
         
            try {
                String input = scanner.nextLine().trim(); // Read user input and trim whitespace
                System.out.println("_________________________________________________________________\n");
                if (input.equalsIgnoreCase("Exit")) {
                   caseTitle(input);
                    return;
                }
                if (input.matches("[1-5]")) {
                    int choice = Integer.parseInt(input);
                    caseType = caselist[choice - 1]; // Get case type from the list
                    System.out.println("You selected: " + caseType);
                    caseDescription(); // Call the case description method
                    return; // Exit the method
                } else {
                  
                    attempts++;
                    if (attempts >= maxAttempts) {
                        System.out.println("Too many invalid attempts. Redirecting to the dashboard...");
                        System.out.println("_________________________________________________________________\n");
                        new Clientservice().dashBoard(ID); // Redirect to dashboard
                        return;
                    }
                    System.out.println("Incorrect choice! Please enter a number between 1 and 5.");
                    System.out.println("_________________________________________________________________\n");
                }
            } catch (Exception e) {
             
                attempts++;
                if (attempts >= maxAttempts) {
                    System.out.println("Too many invalid attempts. Redirecting to the dashboard...");
                    System.out.println("_________________________________________________________________\n");
                    new Clientservice().dashBoard(ID); // Redirect to dashboard
                    return;
                }
                System.out.println("Invalid Input! Please enter a valid number.");
                System.out.println("_________________________________________________________________\n");
            }
        }
    }
    

    public void caseDescription() {
        int attempts = 0;
        while (attempts < 3) {
            System.out.println("Enter case Description:");
            caseDescription = scanner.nextLine().trim(); // Trim whitespace from both ends
            System.out.println("_________________________________________________________________\n");
    
            // Check if the input is "Exit"
            if (caseDescription.equalsIgnoreCase("Exit")) {
                CaseType(CaseID);
                return;
            }
    
            // Validate input: Check if it's empty
            if (caseDescription.isEmpty()) {
                System.out.println("Case Description cannot be empty!");
                System.out.println("_________________________________________________________________\n");
            }
            // Validate input: Only characters, spaces, and numbers allowed
            else if (!caseDescription.matches("[a-zA-Z0-9\\s]+")) {
                System.out.println("Case Description can only contain letters, numbers, and spaces! No special characters are allowed.");
                System.out.println("_________________________________________________________________\n");
            } else {
                assignLawyer(); // Proceed if validation is successful
                return; 
            }
    
            attempts++;
        }
    
        System.out.println("Too many failed attempts! Redirecting to the dashboard...");
        System.out.println("_________________________________________________________________\n");
    }
    

    public void assignLawyer() {
        int count = 0;
        ArrayList<String> lawyerIDs = new ArrayList<>();
        
        
        if (caseType == null || caseType.trim().isEmpty()) {
            System.out.println("Error: Case type is not set. Please select a valid case type before assigning a lawyer.");
            System.out.println("_________________________________________________________________");
            return;
        }
    
        System.out.println("Select Lawyer : ");
        String Query = "SELECT * FROM lawyer WHERE LOWER(specialization) = LOWER(?)"; // Case-insensitive matching
    
        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
    
            preparedStatement.setString(1, caseType); // Pass specialization parameter (caseType)
            ResultSet resultSet = preparedStatement.executeQuery();
    
            // Debug: Log the specialization being queried
            System.out.println("Executing query with specialization: " + caseType);
    
            // Check if the ResultSet is empty
            if (!resultSet.isBeforeFirst()) {
                System.out.println("No lawyers available for the specified specialization.");
                System.out.println("_________________________________________________________________");
                return;
            }
    
            // Process the ResultSet
            while (resultSet.next()) {
                count++;
                lawyerIDs.add(resultSet.getString("lawyer_id"));
                System.out.println(" Lawyer ID: " + resultSet.getString("lawyer_id") + "\n" +
                                   " Name : " + resultSet.getString("full_name") + "\n" +
                                   " Experience : " + resultSet.getString("experience") + " years");
                System.out.println("_________________________________________________________________");
            }
    
          
            if (count > 0) {
                int attempts = 0;
                String selectedLawyerID = null;
    
                while (attempts < 3) {
                    System.out.println("Enter the Lawyer ID you want to assign:");

                    selectedLawyerID = scanner.nextLine().trim();
    
                    if (selectedLawyerID.equalsIgnoreCase("Exit")) {
                   caseDescription();
                        return;
                    }
                    if (!lawyerIDs.contains(selectedLawyerID)) {
                        System.out.println("Invalid Lawyer ID! Please enter a valid Lawyer ID.");
                    } else if (!selectedLawyerID.matches("^[a-zA-Z0-9]+$")) {
                        System.out.println("Invalid input! Lawyer ID should not contain special characters or spaces.");
                    } else {
                        break; // Valid Lawyer ID
                    }
    
                    attempts++;
                    System.out.println("Attempts remaining: " + (3 - attempts));
                    System.out.println("_________________________________________________________________");
    
                    if (attempts >= 3) {
                        System.out.println("Too many failed attempts! Redirecting to the dashboard...");
                        System.out.println("_________________________________________________________________");
                        return;
                    }
                }
    
                if (selectedLawyerID != null && lawyerIDs.contains(selectedLawyerID)) {
                    attempts = 0; // Reset attempts for the next step
                    while (attempts < 3) {
                        System.out.println("Do you want to assign this lawyer?");
                        System.out.println("[1] Yes          [2] No");
                        try {
                            int choice = scanner.nextInt();
                            scanner.nextLine(); 
                            System.out.println("_________________________________________________________________");
    
                            if (choice == 1) {
                                LaywerID = selectedLawyerID;
                                Genratorservice genratorservice = new Genratorservice();
                                CaseID = genratorservice.IDgenrator();
                                System.out.println("Your Case ID: " + CaseID);
                                casedatabase casedatabase = new casedatabase();
                                if (casedatabase.summitCase(CaseID, caseTitle, caseType, caseDescription, clientID, LaywerID)) {
                                    NotificationSystem notificationSystem = new NotificationSystem();
                                    String message = "A new case (ID: " + CaseID + ") has been filed by clientID >>> " + clientID + ".";
                                    notificationSystem.sendNotification(CaseID, clientID, "Client", LaywerID, "Lawyer", message);
                                }
                                return;
                            } else if (choice == 2) {
                                System.out.println("Redirecting to the dashboard...");
                                return;
                            } else {
                                System.out.println("Invalid input - Please choose [1] Yes or [2] No");
                            }
                        } catch (Exception e) {
                            System.out.println("Invalid input - Please choose [1] Yes or [2] No");
                            scanner.nextLine(); // Clear invalid input
                        }
    
                        attempts++;
                        System.out.println("Attempts remaining: " + (3 - attempts));
                        System.out.println("_________________________________________________________________");
                    }
    
                    System.out.println("Too many failed attempts! Redirecting to the dashboard...");
                    System.out.println("_________________________________________________________________");
                }
            }
        } catch (Exception e) {
            e.printStackTrace(); 
        }
    }
    

}
class casedatabase{
    public boolean summitCase(String CaseID,String caseTitle,String caseType,String caseDescription,String clientID,String LaywerID) {
        String Query = "insert into cases(case_id, case_title, case_type, description, client_id, lawyer_id) values(?,?,?,?,?,?)";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, CaseID);
            preparedStatement.setString(2, caseTitle);
            preparedStatement.setString(3, caseType);
            preparedStatement.setString(4, caseDescription);
            preparedStatement.setString(5, clientID);
            preparedStatement.setString(6, LaywerID);

            int done = preparedStatement.executeUpdate();
            if (done > 0) {
                System.out.println("New case summit succesfully:");
                System.out.println("_________________________________________________________________\n");
                return true;

            }
            else{
                System.out.println("Case not summit ! something want wrong");
                System.out.println("_________________________________________________________________\n");
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
                return false;
    }

    public void getCases(){
         
    }


}


