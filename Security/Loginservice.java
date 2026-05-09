package Security;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

import util.Databaseconnection;

public class Loginservice {
    Scanner scanner = new Scanner(System.in);

    public boolean login(String ID, String Password, String Role) {
        String Query = "select * from Users where ID=? and password=? and role=?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, ID);
            preparedStatement.setString(2, Password);
            preparedStatement.setString(3, Role);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean verifyID(String id, String tableName, String columnName) {
        String Query = "SELECT COUNT(*) FROM " + tableName + " WHERE " + columnName + " = ?";
        boolean exists = false;

        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(Query)) {

            preparedStatement.setString(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                int count = resultSet.getInt(1);
                exists = count > 0; 
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return exists;
    }

    public boolean verifyPassword(String id, String password, String tableName, String idColumn, String passwordColumn) {
        String Query = "SELECT " + passwordColumn + " FROM " + tableName + " WHERE " + idColumn + " = ?";
        boolean isVerified = false;

        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(Query)) {

            preparedStatement.setString(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                String storedPassword = resultSet.getString(1);
                isVerified = storedPassword.equals(password); // Compare stored and provided passwords
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return isVerified;
    }
}
