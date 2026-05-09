package CortOfficer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import util.Databaseconnection;

public class cortNotifications 
{ 
          
//======================      =>  Notification Menu  <=   ===================================//

Scanner scanner = new Scanner(System.in);
public void notificationMenu() {
    int attempts = 0; 

    while (true) {
        System.out.println("\n===== Notification Menu =====");
        System.out.println("1. View Notifications         ||        2. Go Back       ");
        System.out.print("Enter your choice: ");
     
        String choice;
        try {
            choice = scanner.nextLine();
            if (choice.equalsIgnoreCase("exit"))
            {
                return;
            }
        } catch (Exception e) {
            attempts++;  
            System.out.println(">>>  ERROR : Invalid input. Please enter a number between 1 and 3.");
            scanner.nextLine();  

            if (attempts >= 3) {
                 
                System.out.println(">>>  ERROR : Invalid attempts: " + attempts + " out of 3.");
                System.out.print(">>>  ERROR :  Too many invalid attempts. Do you want to continue or exit? (Type 'continue' to try again or 'exit' to go back): ");
                String userResponse = scanner.nextLine();
                
                if (userResponse.equalsIgnoreCase("exit")) {
                    System.out.println(">>>  Returning to the main dashboard...");
                    return;
                } else if (userResponse.equalsIgnoreCase("continue")) {
                    attempts = 0;   
                } else {
                    System.out.println(">>>  ERROR : Invalid input. Exiting...");
                    return;
                }
            }
            continue;
        }

        String officerID = CortAuthentication.getOfficerID();
        switch (choice) {
            case "1":
                new cortNotifications().ViewNotification(officerID);  
                attempts = 0;   
                break;
            case "2":
                System.out.println(">>>  Returning to the previous menu...");
                return;
            default:
                attempts++;   
                System.out.println(">>>  ERROR : Invalid choice...     Attempts      --> " + attempts + "/ 3.");
                if (attempts >= 3) {
                    
                    System.out.println(">>>  ERROR : Maximum attempts reached. Exiting...");
                    return;
                }
        }
    }
}


//-----------------------------    =>  View Notification  <=    -------------------------------//

public void ViewNotification(String receive_by_id){
    int count=0;
   // String Query="select message from notifications where receive_by=? ";
   String Query = "SELECT message FROM notifications WHERE receive_by = ? AND receive_by_role ='courtOfficer'";
    try (Connection connection=Databaseconnection.getConnection();
    PreparedStatement preparedStatement=connection.prepareStatement(Query)) {
      preparedStatement.setString(1, receive_by_id);
     ResultSet resultSet=preparedStatement.executeQuery();
      if (!resultSet.isBeforeFirst()) {
         System.out.println(">>>  you have a no Notification!");
      }
  
     while (resultSet.next()) {
      count++;
      System.out.println("------------------------------------------------------------");
          System.out.println(count+". "+resultSet.getString("message"));
      System.out.println("------------------------------------------------------------");
 
     }
      
    } catch (Exception e) {
      e.printStackTrace();
    }
  }
  
//-----------------------------    =>  Send Notification  <=    -------------------------------//


    public void sendNotification(String caseID,String sendBy, String sendByRole, String receiveBy, String receiveByRole, String message) {
    String query = "INSERT INTO Notifications (case_id, send_by, send_by_role, receive_by, receive_by_role, message) VALUES (?, ?, ?, ?, ?, ?)";
    try (Connection conn = Databaseconnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(query)) {
        stmt.setString(1, caseID); 
        stmt.setString(2, sendBy);
        stmt.setString(3, sendByRole);
        stmt.setString(4, receiveBy);
        stmt.setString(5, receiveByRole);
        stmt.setString(6, message);

      int done=  stmt.executeUpdate();
      if (done>0) {
        System.out.println(">>>  Notification send successfully.");
      }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

//=============================   ->                      <-    ===============================//

public String[] getofficerInformation(String ID) {
    String Query = "select full_name from courtofficers where officer_id=? ";
    String[] lawyerData = new String[1];
    try (Connection connection = Databaseconnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
        preparedStatement.setString(1, ID);
        ResultSet resultSet = preparedStatement.executeQuery();
        if (resultSet.next()) {
            lawyerData[0] = resultSet.getString("full_name");
           
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return lawyerData;
}

}
