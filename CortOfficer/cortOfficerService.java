package CortOfficer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;

import util.Databaseconnection;
public class cortOfficerService 
{
    Scanner scanner = new Scanner(System.in);

    
    // public void authentication() {
    //     String welcome = "W E L C O M E    TO   C O U R T - O F F I C E R  DASHBOARD !\n";
    //     String login = "            PLEASE LOG IN TO YOUR ACCOUNT  ";
    //     String both = welcome + "\n" + login;
    
    //     try {
    //         for (int i = 0; i < both.length(); i++) {
    //             Thread.sleep(10);
    //             System.out.print(both.charAt(i));
    //         }
    //         System.out.println("\n");
    //         CortAuthentication cortAuthentication = new CortAuthentication();
    //         cortAuthentication.login();
    //     } catch (Exception e) {
    //         System.out.println(e);
    //     }
    // }
    
    //=======================   Check  ID  Is   Valid  Or  Not  =====================================//
    
    // public int getValidatedCaseId() {
    //     System.out.print("Enter Case ID (or type 'exit' to go back): ");
    //     while (true) {
    //         String input = scanner.nextLine().trim();
    //         if (input.equalsIgnoreCase("exit")) {
    //             System.out.println("Returning to the previous menu...");
    //             return -1;  
    //         }
    //         try {
    //             return Integer.parseInt(input);
    //         } catch (NumberFormatException e) {
    //             System.out.print("Invalid Case ID. Please enter a valid numeric Case ID (or 'exit' to go back): ");
    //         }
    //     }
    // }
    
    //=======================     =>   Assigned case menu     <=   =====================================//
    
    public void viewAssignedCaseMenu() {
        boolean running = true;
    
        while (running) {
            displayMenu();
    
            int choice = getValidChoice();
            if (choice == -1)  new CourtOfficerDashboard().cortDashboard();; // Exit condition: back to the previous menu
    
            String officer_ID = CortAuthentication.getOfficerID();
            switch (choice) {
                case 1:
                    new cortOfficerService().viewTotalAssignCases(officer_ID);
                    break;
                case 2:
                    new cortOfficerService().ViewCaseDetailsMenu();
                    break;
                case 3:
                    System.out.println("Returning to Main Menu...");
                    new CourtOfficerDashboard().cortDashboard();
                    break;
                default:
                    System.out.println(">>>  ERROR : Invalid choice. Please select an option between 1 and 4.");
            }
        }
    }
    
    public void displayMenu() {
         
        System.out.println("\n╔═════════════════════════════════════════════════════════════╗");
        System.out.println("║    >>            View Assigned Case Menu            <<      ║");
        System.out.println("╠═════════════════════════════════════════════════════════════╣");
        System.out.println("║ 1. View All Assigned Cases     ││   2. View Case Details    ║");
        System.out.println("╠─────────────────────────────────────────────────────────────╣");
        System.out.println("║ 3. Return To Main Menu         ||                           ║");
        System.out.println("╚═════════════════════════════════════════════════════════════╝");
        System.out.print(">> Enter your choice : \n");
    }
    
    public int getValidChoice() {
        int invalidAttempts = 0;
    
        while (invalidAttempts < 3) {
             
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("exit")) {
                System.out.println("Returning to the previous menu...");
                return -1;  
            }
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= 3) {
                    return choice;
                } else {
                    System.out.println(">>>  ERROR : Invalid choice. Please select a number between 1 and 4.");
                }
            } catch (NumberFormatException e) {
                System.out.println(">>>  ERROR : Invalid input. Please enter a valid number.");
            }
            invalidAttempts++;
        }
    
        handleTooManyInvalidAttempts();
        return -1;
    }
    
    public void handleTooManyInvalidAttempts() {
        System.out.println("Too many invalid attempts.");
        System.out.print("Would you like to go back to the main menu (type 'back') or continue (type 'continue')? \n");
        String response = scanner.nextLine().trim().toLowerCase();
    
        switch (response) {
            case "back":
                System.out.println("Returning to Main Menu...\n");
                new CourtOfficerDashboard().cortDashboard();
                break;
            case "continue":
                System.out.println("You may try again.");
                break;
            default:
                System.out.println("Invalid response. Exiting the program...\n");
        }
    }
    
    //=======================     =>   View Total Case Count      <=   =====================================//
    
    public void viewTotalAssignCases(String officerID) {
        String query = "SELECT COUNT(*) AS total_cases FROM cases WHERE court_officer_id = ?";
        int maxAttempts = 3;
    
        boolean isValidInput = false;
        while (!isValidInput) {
            try (Connection connection = Databaseconnection.getConnection();
                 PreparedStatement preparedStatement = connection.prepareStatement(query)) {
    
                preparedStatement.setString(1, officerID);
    
                try (ResultSet resultSet = preparedStatement.executeQuery()) {
                    if (resultSet.next()) {
                        System.out.println("Total number of cases: " + resultSet.getInt("total_cases"));
    
                        int attempts = 0;
                        while (attempts < maxAttempts) {
                            System.out.println("\n+-------------------------------------------------------------------------+");
                            System.out.println("|  Do you want to see full details of the case? || Press ->  1            |");
                            System.out.println("|  For back to previous menu                    || Press  -> 0            |");
                            System.out.println("+-------------------------------------------------------------------------+");
                            System.out.print("Enter your choice (or type 'exit' to go back): \n");
    
                            String input = scanner.nextLine().trim();
                            if (input.equalsIgnoreCase("exit")) {
                                System.out.println("Returning to the previous menu...\n");
                                new cortOfficerService().viewAssignedCaseMenu();
                                return;
                            }
    

                            
                            try {
                                int choice = Integer.parseInt(input);
                                if (choice == 1) {
                                    new cortOfficerService().searchByCourtOfficerId();
                                    isValidInput = true;
                                } else if (choice == 0) {
                                    new cortOfficerService().viewAssignedCaseMenu();
                                    isValidInput = true;
                                } else {
                                    System.out.println("Invalid input! Please press 1 or 0...\n");
                                }
                            } catch (NumberFormatException e) {
                                System.out.println(">>>  ERROR : Invalid input! Please enter a number (1 or 0)...\n");
                            }
    
                            attempts++;
                            if (attempts >= maxAttempts) {
                                System.out.println("\nToo many invalid attempts.");
                                System.out.print("Would you like to 'continue' or 'back' to return to the menu: \n");
                                String response = scanner.nextLine().trim().toLowerCase();
                                if (response.equalsIgnoreCase("exit") || response.equalsIgnoreCase("back")) 
                                {
                                    new cortOfficerService().viewAssignedCaseMenu();
                                    isValidInput = true;
                                } else if (response.equalsIgnoreCase("continue")) {
                                    attempts = 0;
                                    System.out.println("Retrying...");
                                } else {
                                    System.out.println(">>>  ERROR : Invalid response. Returning to the main menu...\n");
                                    new cortOfficerService().viewAssignedCaseMenu();
                                    isValidInput = true;
                                }
                            }
                        }
                    }  else {
                      System.out.println(">>>  ERROR : No cases found...");
                        isValidInput = true;
                    }
                }
            } catch (SQLException e) {
                System.err.println(">>>  ERROR : Error fetching total cases: " + e.getMessage());
            } catch (Exception e) {
                System.err.println(">>>  ERROR : An unexpected error occurred: " + e.getMessage());
            }
        }
    }
    
//======================= =>  Search Case by CaseID or Cortofficer ID    <=     =================//

public void ViewCaseDetailsMenu() {
    int invalidAttempts = 0; 
    final int MAX_INVALID_ATTEMPTS = 3; 
    boolean validChoice = false;

    while (!validChoice) {
        System.out.println("\n1. Search By Case ID      ||      2. Search By Court Officer ID    ||    For Back = (0)");
        System.out.print(">>>  Enter your choice (or type 'exit' to go back): ");

        String input = scanner.next().trim(); 

         
        if (input.equalsIgnoreCase("exit")) {
            System.out.println(">>>  Returning to previous menu...\n");
            new cortOfficerService().viewAssignedCaseMenu();
            return;  
        }

        try {
            int choice = Integer.parseInt(input);  

            if (choice == 1) {
                new cortOfficerService().searchByCaseId();
                validChoice = true; 
            } else if (choice == 2) {
                new cortOfficerService().searchByCourtOfficerId();
                validChoice = true; 
            } else if (choice == 0) {
                new cortOfficerService().viewAssignedCaseMenu();
                validChoice = true;
            } else {
                invalidAttempts++;
                System.out.println(">>>  ERROR : Invalid input!  -->    Attempt left = " + (MAX_INVALID_ATTEMPTS - invalidAttempts) + "/" + MAX_INVALID_ATTEMPTS);
            }
        } catch (InputMismatchException e) {
            invalidAttempts++;
            System.out.println(">>>  ERROR : Invalid input type!  -->    Attempt left = " + (MAX_INVALID_ATTEMPTS - invalidAttempts) + "/" + MAX_INVALID_ATTEMPTS);
            scanner.next();  
        } catch (NoSuchElementException e) {
            System.out.println(">>>  ERROR : (Ctrl+Z or EOF). Returning to previous menu...");
            new cortOfficerService().viewAssignedCaseMenu();
            validChoice = true;  
        } catch (IllegalStateException e) {
            System.out.println(">>>  ERROR : Scanner is closed unexpectedly. Returning to previous menu...\n");
            new cortOfficerService().viewAssignedCaseMenu();
            validChoice = true;  
        }

        if (invalidAttempts >= MAX_INVALID_ATTEMPTS) {
            System.out.println("\n>>>  ERROR : Too many invalid attempts. Returning to previous menu...\n");
            new cortOfficerService().viewAssignedCaseMenu();
            return;  
        }
    }
}

//=======================     =>   Search Case By Court Officer ID    <=   =====================================//
public void searchByCourtOfficerId() {
    String query = """
        SELECT DISTINCT
        c.case_id, c.case_title, c.case_type, c.description,
        c.filing_date, c.status, c.status_by_court,
        cd.full_name AS client_name, cd.phone_number AS client_phone,
        IFNULL(u.full_name, 'Not approved by lawyer') AS lawyer_name,
        IFNULL(u.email, 'Not approved by lawyer') AS lawyer_phone,
        IF(d.document_id IS NOT NULL, 'Yes', 'No') AS document_uploaded
        FROM cases c
        JOIN clientdetails cd ON c.client_id = cd.client_id
        LEFT JOIN users u ON c.lawyer_id = u.id
        LEFT JOIN documents d ON c.case_id = d.case_id
        WHERE c.court_officer_id = ?;
    """;

    try (Connection connection = Databaseconnection.getConnection();
         PreparedStatement preparedStatement = connection.prepareStatement(query)) {

        preparedStatement.setString(1, CortAuthentication.getOfficerID());
        ResultSet resultSet = preparedStatement.executeQuery();

        Set<Integer> printedCaseIds = new HashSet<>();
        boolean dataFound = false;

        while (resultSet.next()) {
            int caseId = resultSet.getInt("case_id");
            if (!printedCaseIds.contains(caseId)) {  
                printedCaseIds.add(caseId);
                dataFound = true;

                System.out.println("\nCase Details:");
                System.out.println("Case ID              :>    " + caseId);
                System.out.println("Title                :>    " + resultSet.getString("case_title"));
                System.out.println("Type                 :>    " + resultSet.getString("case_type"));
                System.out.println("Description          :>    " + resultSet.getString("description"));
                System.out.println("Filing Date          :>    " + resultSet.getDate("filing_date"));
                System.out.println("Status               :>    " + resultSet.getString("status"));
                System.out.println("Status by Court      :>    " + resultSet.getString("status_by_court"));

                System.out.println("\nClient Details:");
                System.out.println("Name                 :>    " + resultSet.getString("client_name"));
                System.out.println("Phone                :>    " + resultSet.getString("client_phone"));

                System.out.println("\nLawyer Details:");
                System.out.println("Name                 :>    " + resultSet.getString("lawyer_name"));
                System.out.println("Phone                :>    " + resultSet.getString("lawyer_phone"));

                System.out.println("\nDocuments Uploaded   :>    " + resultSet.getString("document_uploaded"));
                System.out.println("--------------------------");
            }
        }

        if (!dataFound) {
            System.out.println(">>>  ERROR : No cases found for Court Officer ID: " + CortAuthentication.getOfficerID());
        }
    } catch (SQLException e) {
        System.err.println(">>>  ERROR :  fetching case details: " + e.getMessage());
    }
}

//=======================     =>   View All Case Details   <=   =====================================//
public void searchByCaseId() {
    int attempts = 0;  
    final int MAX_ATTEMPTS = 3;   
    
    System.out.println("------------------------------------------------------");
    System.out.println("               Case Search Menu");
    System.out.println("------------------------------------------------------");
    System.out.print(">>>  Please Enter Case ID (or type 'exit' to go back): ");
    
     
    while (attempts < MAX_ATTEMPTS) {
        String input = scanner.nextLine().trim();  
        
        if (input.equalsIgnoreCase("exit")) {  
            System.out.println(">>>  Returning to the previous menu...\n");
            new cortOfficerService().viewAssignedCaseMenu();  
            return;  
        }
        
        try {
            int caseId = Integer.parseInt(input);   

             
            if (!isCaseAssignedToOfficer(caseId)) {
                attempts++;  
                System.out.println(">>>  ERROR : This case is not assigned to you. Access denied.");
                if (attempts >= MAX_ATTEMPTS) {
                    System.out.println(">>>  ERROR : Maximum invalid attempts reached. Returning to the previous menu...\n");
                    new cortOfficerService().viewAssignedCaseMenu();   
                    return;   
                }
                System.out.println("You have " + (MAX_ATTEMPTS - attempts) + " attempts remaining...");
                System.out.print(">>>  ERROR : Please enter a valid Case ID (or 'exit' to go back):\n ");
                continue;  
            }

            String query = """
                SELECT
                c.case_id, c.case_title, c.case_type, c.description,
                c.filing_date, c.status, c.status_by_court,
                cd.full_name AS client_name, cd.phone_number AS client_phone,
                IFNULL(u.full_name, 'Not approved by lawyer') AS lawyer_name,
                IFNULL(u.email, 'Not approved by lawyer') AS lawyer_phone,
                IF(d.document_id IS NOT NULL, 'Yes', 'No') AS document_uploaded
                FROM cases c
                JOIN clientdetails cd ON c.client_id = cd.client_id
                LEFT JOIN users u ON c.lawyer_id = u.id
                LEFT JOIN documents d ON c.case_id = d.case_id
                WHERE c.case_id = ?;
            """; 

            try (Connection connection = Databaseconnection.getConnection();
                 PreparedStatement preparedStatement = connection.prepareStatement(query)) {

                preparedStatement.setInt(1, caseId);
                ResultSet resultSet = preparedStatement.executeQuery();

                if (resultSet.next()) {
                    System.out.println("\nCase Details:");
                    System.out.println("Case ID          :>     " + resultSet.getInt("case_id"));
                    System.out.println("Title            :>     " + resultSet.getString("case_title"));
                    System.out.println("Type             :>     " + resultSet.getString("case_type"));
                    System.out.println("Description      :>     " + resultSet.getString("description"));
                    System.out.println("Filing Date      :>     " + resultSet.getDate("filing_date"));
                    System.out.println("Status           :>     " + resultSet.getString("status"));
                    System.out.println("Status by Court  :>     " + resultSet.getString("status_by_court"));
                    
                    System.out.println("\nClient Details:");
                    System.out.println("Name             :>     " + resultSet.getString("client_name"));
                    System.out.println("Phone            :>     " + resultSet.getString("client_phone"));
                    
                    System.out.println("\nLawyer Details:");
                    System.out.println("Name             :>     " + resultSet.getString("lawyer_name"));
                    System.out.println("Phone            :>     " + resultSet.getString("lawyer_phone"));
                    
                    System.out.println("\nDocuments Uploaded:   " + resultSet.getString("document_uploaded"));
                } else {
                    System.out.println(">>>  ERROR : No case found for Case ID :>   " + caseId);
                }
            } catch (SQLException e) {
                System.err.println(">>>  ERROR : Error fetching case details: " + e.getMessage());
            }
            
            return;   
            
        } catch (NumberFormatException e) {
            attempts++;   
            if (attempts >= MAX_ATTEMPTS) {
                System.out.println(">>>  ERROR : Maximum invalid attempts reached. Returning to the previous menu...\n");
                new cortOfficerService().viewAssignedCaseMenu();   
                return;   
            }
            System.out.println(">>>  ERROR : Invalid Case ID format. You have " + (MAX_ATTEMPTS - attempts) + " attempts remaining.\n");
            System.out.print(">>>  ERROR : Please enter a valid numeric Case ID (or 'exit' to go back): \n");
        }
    }
}
//--------------------->    Is Assigned To Officer Or NOt     <------------------------------//

public boolean isCaseAssignedToOfficer(int caseId) {
    String query = "SELECT court_officer_id FROM cases WHERE case_id = ?";

    try (Connection connection = Databaseconnection.getConnection();
         PreparedStatement preparedStatement = connection.prepareStatement(query)) {

        preparedStatement.setInt(1, caseId);
        ResultSet resultSet = preparedStatement.executeQuery();

        if (resultSet.next()) {
            int assignedCourtOfficerId = resultSet.getInt("court_officer_id");
            return assignedCourtOfficerId == Integer.parseInt(CortAuthentication.getOfficerID());
        }
    } catch (SQLException e) {
        System.out.println(">>>  ERROR :  checking case assignment: " + e.getMessage());
    }

    return false;
}
 
//=============================    --> ------------------ <--     -------------------------------//

}
