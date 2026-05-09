package Notification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import util.Databaseconnection;

public class NotificationSystem {
    
    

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
        System.out.println("Notification send successfully.");
      }
    } catch (SQLException e) {
        e.printStackTrace();
    }
}


public void getNotification(String receive_by_id){
  int count=0;
  String Query="select message from notifications where receive_by=? ";
  
  try (Connection connection=Databaseconnection.getConnection();
  PreparedStatement preparedStatement=connection.prepareStatement(Query)) {
    preparedStatement.setString(1, receive_by_id);
   ResultSet resultSet=preparedStatement.executeQuery();
    if (!resultSet.isBeforeFirst()) {
       System.out.println("you have a no Notification!");
    }

   while (resultSet.next()) {
    count++;
    System.out.println("--------------------------------------------------------------------------------------------");
        System.out.println(count+". "+resultSet.getString("message"));
    System.out.println("--------------------------------------------------------------------------------------------");
   }
    
  } catch (Exception e) {
    e.printStackTrace();
  }
}
}
