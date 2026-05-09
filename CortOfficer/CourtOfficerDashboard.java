package CortOfficer;
import util.Databaseconnection;
import java.sql.*;
import java.util.NoSuchElementException;
import java.util.Scanner;

import Main.Main;
public class CourtOfficerDashboard {
              
    public final Scanner scanner = new Scanner(System.in);

        public void cortDashboard() 
        {            
            int ctrlZAttemptCount = 0;  

            while (true) {
                displayMenu();
    
                
                int choice = getValidatedChoice(1, 6, ctrlZAttemptCount);  
    
                if (choice == -1) {
                     
                    System.out.println("Too many Ctrl+Z attempts. Exiting or redirecting...");
                     new CourtOfficerDashboard().cortDashboard();
                    return;
                }
    
                String court_officerID = CortAuthentication.getOfficerID();
                try (Connection connection = Databaseconnection.getConnection()) {
                    switch (choice) {
                        case 1:
                            new cortOfficerService().viewAssignedCaseMenu();
                            break;
                        case 2:
                            new updatedFieldRecords().updateStatusMenu();
                            break;
                        case 3:
                            new cortDocumentService().documentViewHandler(court_officerID);
                            break;
                        case 4:
                            new cortNotifications().notificationMenu();
                            break;
                        case 5:
                            new updatedFieldRecords().readCaseUpdateRecords();
                            break;
                        case 6:
                            new CourtOfficerDashboard().LogOut();
                            break;
                        default:
                            System.out.println("Invalid choice....!");
                    }
                } catch (SQLException e) {
                    System.err.println("Database connection error: " + e.getMessage());
                }
     
            }
        }
    
        public void displayMenu() { 
            cortNotifications cortnotification=new cortNotifications();
            String[] lawyerData=cortnotification.getofficerInformation(CortAuthentication.getOfficerID());
          
            System.out.println("\n╔══════════════════════════════════════════════════════════════════════════════╗");
            System.out.printf("║   %-74s ║\n", " WELCOME   TO COURT OFFICER   ->>>            USER   ->>    " + lawyerData[0]);
            System.out.println("╠══════════════════════════════════════════════════════════════════════════════╣");
            System.out.println("║                              Main Dashboard Menu                             ║");
            System.out.println("╚══════════════════════════════════════════════════════════════════════════════╝");
            System.out.println("+─────────────────────────────────────────────────────────────────────────────+");
            System.out.println("│  1. View Cases Details             ││   2. Manage Case Status & Hearings    │");
            System.out.println("│  3. Document Management            ││   4. Notifications                    │");
            System.out.println("│  5. See All Type Records           ││   6. Log Out                          │");
            System.out.println("+─────────────────────────────────────────────────────────────────────────────+");
            System.out.print(">>   Enter your choice: \n");
            
            
        }
    
        public int getValidatedChoice(int min, int max, int ctrlZAttemptCount) {
            int attempts = 0;
    
            while (attempts < 3) {
                try {
                    String userInput = scanner.nextLine().trim();  
                  if(userInput.equalsIgnoreCase("exit"))
                  {
                    new CortAuthentication().login();
                  }
 
                    if (userInput.isEmpty()) {
                        attempts++;
                        System.out.println(">>>  ERROR : Input cannot be empty. Please try again.");
                        continue;
                    }
    
                    
                    if (userInput.equalsIgnoreCase("^Z") || userInput.equalsIgnoreCase("")) {
                        ctrlZAttemptCount++;
                        System.out.println(">>>  ERROR : No input detected (Ctrl+Z or EOF). Attempt " + ctrlZAttemptCount + "/3");
    
                        if (ctrlZAttemptCount >= 3) {
                            return -1;  
                        }
                        continue;
                    }
    
                     
                    int choice = Integer.parseInt(userInput);
                    if (choice >= min && choice <= max) {
                        return choice;
                    } else {
                        System.out.print(">>>  ERROR : Invalid choice. Please enter a number between " + min + " and " + max + ": ");
                    }
    
                } catch (NumberFormatException e) {
                     
                    attempts++;
                    System.out.println(">>>  ERROR : Invalid choice. Please enter a number between " + min + " and " + max + ": ");
                } catch (NoSuchElementException e) {
                     
                    ctrlZAttemptCount++;
                    System.out.println(">>>  ERROR : No input detected (Ctrl+Z or EOF). Attempt " + ctrlZAttemptCount + "/3");
    
                    if (ctrlZAttemptCount >= 3) {
                        return -1;  
                    }
                } catch (Exception e) {
                    System.out.println(">>>  ERROR : Invalid input. Please try again.");
                }
    
                attempts++;
            }
    
            System.out.println(">>>  ERROR : Too many invalid attempts. Restarting...");
            return 6;  
        }
    

//====================              log out        =================================================//  

  public void LogOut() {

    try {
        String out = "\nLogging Out...\n";
        String thank = "Thank you!";
        for (char c : (out + thank).toCharArray()) {
            Thread.sleep(50);
            System.out.print(c);
        }
        System.out.println();
        new Main().homepage();
    } catch (Exception e) {
        System.out.println(e.getMessage());
    }
}

//=============================      ->                    <-     =================================//

}
