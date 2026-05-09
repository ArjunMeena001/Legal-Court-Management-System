package Security;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

import util.Databaseconnection;
import util.Validator;
import util.Verification;

public class ForgetPassword {

    private static final int MAX_ATTEMPTS = 3;
    private final Scanner scanner = new Scanner(System.in);

    public boolean forgetPassword(String ID) throws Exception {
        Validator validator = new Validator();
        Verification verification = new Verification();

        if (verification.OTPverification()) {
            System.out.println("OTP verified successfully!");

            int attempts = 0;

            while (attempts < MAX_ATTEMPTS) {
                System.out.println("Enter New Password: ");
                String newPassword = scanner.nextLine();

                if (validator.isValidPassword(newPassword)) {
                    System.out.println("Enter Confirm Password: ");
                    String confirmPassword = scanner.nextLine();

                    if (newPassword.equals(confirmPassword)) {
                        if (updatePassword(ID, confirmPassword)) {
                            System.out.println("Password Reset Successfully!");
                            return true;
                        } else {
                            System.out.println("Failed to reset password. Something went wrong!");
                            return false;
                        }
                    } else {
                        attempts++;
                        System.out.println("Passwords do not match! Attempts left: " + (MAX_ATTEMPTS - attempts));
                    }
                } else {
                    attempts++;
                    System.out.println("Password is invalid. Please ensure the following:");
                    System.out.println("- Length between 8 and 16 characters.");
                    System.out.println("- At least one uppercase letter.");
                    System.out.println("- At least one special character. Example: Sumit@123");
                    System.out.println("Attempts left: " + (MAX_ATTEMPTS - attempts));
                }
            }

            System.out.println("Maximum attempts reached! Please try again later.");
        } else {
            System.out.println("OTP verification failed!");
        }

        return false;
    }

    public boolean updatePassword(String userID, String newPassword) {
        String query = "UPDATE users SET password = ? WHERE Id = ?";
        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, newPassword);
            preparedStatement.setString(2, userID);

            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("An error occurred while updating the password.");
            e.printStackTrace();
            return false;
        }
    }

    public void closeScanner() {
        if (scanner != null) {
            scanner.close();
        }
    }
}
