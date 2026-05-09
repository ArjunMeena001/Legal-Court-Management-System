package Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import util.Databaseconnection;

public class Loginservice {
    public boolean login(String ID, String Password, String Role) {
        String Query = "SELECT * FROM Users WHERE ID=? AND password=? AND role=?";
        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            
            preparedStatement.setString(1, ID);
            preparedStatement.setString(2, Password);
            preparedStatement.setString(3, Role);

            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next(); 
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false; 
    }

    public boolean isValidClientID(String ID) {
        String Query = "SELECT * FROM Users WHERE ID=?";
        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            
            preparedStatement.setString(1, ID);

            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next(); 
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false; 
    
}
}