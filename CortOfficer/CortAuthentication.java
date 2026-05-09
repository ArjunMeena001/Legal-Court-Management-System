package CortOfficer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;
import Main.Main;
import util.Databaseconnection;

public class CortAuthentication {

    Scanner scanner = new Scanner(System.in);
    private static String officerID;
    
// ================== -> LOGIN METHOD <- =============================================//

    public void login() {
        int idAttemptCount = 0;
        int passwordAttemptCount = 0;
        int ctrlZAttemptCount = 0;

        while (true) {
            try {
                System.out.println("______________________________________________________\n");
                System.out.println(" PLEASE LOGIN  >>\n");
                System.out.print("Enter Your Court Officer ID : \n");
                String officerID;

                try {
                    officerID = readString();
                } catch (NoSuchElementException e) {
                    ctrlZAttemptCount++;
                    System.out.println("No input detected (Ctrl+Z or EOF). Attempt " + ctrlZAttemptCount + "/3");

                    if (ctrlZAttemptCount >= 3) {
                        System.out.println("Your account is frozen for 15 seconds. Please wait...");
                        for (int i = 0; i < 15; i++) {
                            Thread.sleep(1000);
                            System.out.print(".");
                        }
                        System.out.println("\nYou can try again now.");
                        System.out.println("______________________________________________________");
                        ctrlZAttemptCount = 0;
                        continue;
                    }
                    continue;
                }

                if (officerID.equalsIgnoreCase("exit")) {
                    System.out.println("Returning to the previous menu...");
                    new Main().homepage();
                    return;
                }

                CortAuthentication.setofficerid(officerID);

                if (!isValidID(officerID)) {
                    idAttemptCount++;
                    System.out.println("Invalid Court Officer ID! Attempt " + idAttemptCount + "/3");

                    if (idAttemptCount >= 3) {
                        if (!askToRetryOrGoBack()) {
                            new Main().homepage();
                            return;
                        } else {
                            idAttemptCount = 0;
                            continue;
                        }
                    }
                    continue;
                }

                System.out.println("ID verified. Please enter your password :");
                System.out.println("______________________________________________________");

                while (passwordAttemptCount < 3) {
                    System.out.print("Password: ");
                    String password;

                    try {
                        password = readString();
                    } catch (NoSuchElementException e) {
                        ctrlZAttemptCount++;
                        System.out.println("No input detected (Ctrl+Z or EOF). Attempt " + ctrlZAttemptCount + "/3");

                        if (ctrlZAttemptCount >= 3) {
                            System.out.println("Your account is frozen for 15 seconds. Please wait...");
                            for (int i = 0; i < 15; i++) {
                                Thread.sleep(1000);
                                System.out.print(".");
                            }
                            System.out.println("\nYou can try again now.");
                            System.out.println("______________________________________________________");

                            ctrlZAttemptCount = 0;
                            continue;
                        }
                        continue;
                    }

                    if (password.equalsIgnoreCase("exit")) {
                        System.out.println("Returning to the previous menu...");
                        new CortAuthentication().login();
                        return;
                    }

                    String validationMessage = new CortAuthentication().isValidPassword(password);

                    if (!validationMessage.equals("Valid")) {
                        passwordAttemptCount++;
                        System.out.println(validationMessage + " Attempt " + passwordAttemptCount + "/3");
                        continue;
                    }

                    if (fetchLoginInfo(officerID, password, "courtofficer")) {
                        String success = "Login Successful.....";
                        for (int i = 0; i < success.length(); i++) {
                            Thread.sleep(50);
                            System.out.print(success.charAt(i));
                        }
                        System.out.println("");
                        new CourtOfficerDashboard().cortDashboard();
                        return;
                    } else {
                        passwordAttemptCount++;
                        System.out.println("Incorrect password! Attempt " + passwordAttemptCount + "/3");
                    }
                }

                System.out.println("Maximum password attempts. Forget your password? (yes/no)");
                String choice = readString();

                if (choice.equalsIgnoreCase("yes")) {
                    passwordAttemptCount = 0;
                    forgetPassword(officerID);
                } else {
                    if (!askToRetryOrGoBack()) {
                        new Main().homepage();
                        return;
                    } else {
                        passwordAttemptCount = 0;
                    }
                }
            } catch (NoSuchElementException e) {
                System.out.println("Invalid input... (Ctrl+Z or EOF). Exiting...");
                new CortAuthentication().login();
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

/* ========================== ASK USER TO THEY WANT TO DO RETRY OR GO BACK  =========================*/

    public boolean askToRetryOrGoBack() {
        int retryAttemptCount = 0;

        while (true) {
            System.out.print("Try again or go back? (try/back/exit): ");
            String choice = scanner.nextLine().trim().toLowerCase();

            if (choice.equals("try")) {
                return true;
            } else if (choice.equals("back") || choice.equals("exit")) {
                System.out.println("Returning to the previous menu...");
                return false;
            } else {
                retryAttemptCount++;
                System.out.println("Invalid input! Attempt " + retryAttemptCount + "/3");

                if (retryAttemptCount >= 3) {
                    System.out.println("Too many invalid attempts. Exiting or going back to the homepage...");
                    new Main().homepage();
                    return false;
                }
            }
        }
    }

/*      ============================ READ STRING INPUT ======================================== */

    public String readString() throws NoSuchElementException {
        try {
            String input = scanner.nextLine().trim();
            return input;
        } catch (NoSuchElementException e) {
            scanner = new Scanner(System.in);
            throw e;
        }
    }

    /*     ====================== FETCHING ID THIS ID IS VALID OR NOT  ============================== */

    public boolean isValidID(String officerID) {
        String query = "SELECT * FROM Users WHERE ID = ?";
        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, officerID);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    String role = resultSet.getString("role");
                    if ("courtofficer".equalsIgnoreCase(role)) {
                        return true;
                    } else {
                        System.out.println("This ID belongs to a " + role + ", not a Court Officer.");
                        return false;
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error while validating Court Officer ID: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    /*     ========================== FETCHING PASSWORD TO THIS PASSWROD IS VALID OR NOT ======================*/

    public String isValidPassword(String password) {

        if (password.equalsIgnoreCase("exit")) {
            new CortAuthentication().forgetPassword(password);

        }

        if (password.length() < 8) {
            return "Password must be at least 8 characters long.";
        }
        if (!password.matches(".*[A-Z].*")) {
            return "Password must have one uppercase letter.";
        }
        if (!password.matches(".*\\d.*")) {
            return "Password must include one number.";
        }
        if (!password.matches(".*[@#$%^&+=].*")) {
            return "Password must have one special character (@, #, $, etc.).";
        }
        return "Valid";
    }

    /* ====================== FETCHING LOGIN OFFICER DETAILS IN DATABSE ================================ */

    public boolean fetchLoginInfo(String officerID, String password, String role) {
        String query = "SELECT * FROM Users WHERE ID = ? AND password = ? AND role = ?";
        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, officerID);
            preparedStatement.setString(2, password);
            preparedStatement.setString(3, role);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next();
            }
        } catch (Exception e) {
            System.out.println("Error while fetching login information: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /* ================== FORGET PASSWORD   ============================================================== */

    public void forgetPassword(String officerID) {
        int otpAttemptCount = 0;
        int ctrlZAttemptCount = 0;
        int maxAttempts = 3;
        System.out.println("------------------------------------------------------------------");
        System.out.println("       <      NOW  YOU  CAN FORGET YOUR PASSWORD        >  ");
        System.out.println("------------------------------------------------------------------");
        try {
            Random random = new Random();
            int otp = 1000 + random.nextInt(9000);
            System.out.println("Your OTP for password reset is: " + otp);

            while (otpAttemptCount < maxAttempts) {
                System.out.print("Enter the OTP : ");
                String enteredOtp;

                try {
                    enteredOtp = readString();
                } catch (NoSuchElementException e) {
                    ctrlZAttemptCount++;
                    System.out.println(
                            "No input detected (Ctrl+Z or EOF). Attempt " + ctrlZAttemptCount + "/" + maxAttempts);

                    if (ctrlZAttemptCount >= maxAttempts) {
                        System.out.println("Too many no-input attempts. Returning to login dashboard...");
                        new CortAuthentication().login();
                        return;
                    }
                    continue;
                }

                if (String.valueOf(otp).equals(enteredOtp)) {
                    System.out.println("OTP Verified Successfully.... ");

                    while (true) {
                        System.out.print("Enter your new password ");
                        String newPassword;

                        try {
                            newPassword = readString();
                        } catch (NoSuchElementException e) {
                            ctrlZAttemptCount++;
                            System.out.println("No input detected (Ctrl+Z or EOF). Attempt " + ctrlZAttemptCount + "/"
                                    + maxAttempts);

                            if (ctrlZAttemptCount >= maxAttempts) {
                                System.out.println("Too many no-input attempts. Returning to login dashboard...");
                                new CortAuthentication().login();
                                return;
                            }
                            continue;
                        }

                        String validationMessage = new CortAuthentication().isValidPassword(newPassword);

                        if (!validationMessage.equals("Valid")) {
                            System.out.println(validationMessage);
                            continue;
                        }

                        if (updatePassword(officerID, newPassword)) {
                            System.out.println("Password reset successfully!");
                            return;
                        } else {
                            System.out.println("Failed to reset password. Please try again later.");
                            return;
                        }
                    }
                } else {
                    otpAttemptCount++;
                    System.out.println("Invalid OTP. Attempt " + otpAttemptCount + "/" + maxAttempts);

                    if (otpAttemptCount >= maxAttempts) {
                        System.out.println("Too many failed OTP attempts. Returning to login dashboard...");
                        new CortAuthentication().login();
                        return;
                    }

                    System.out.println("   \n1. Retry OTP (or type 'exit')");
                    String choice;

                    try {
                        choice = readString();
                    } catch (NoSuchElementException e) {
                        System.out.println("Invalid input. Returning to login dashboard...");
                        new CortAuthentication().login();
                        return;
                    }

                    if (choice.equals("1") || choice.equalsIgnoreCase("exit")) {
                        new CortAuthentication().login();
                        return;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("An error occurred during password reset: " + e.getMessage());
            e.printStackTrace();
        }
    }

     
    // ======================= -> update password method <- =================================//

    public boolean updatePassword(String officerID, String newPassword) {
        String query = "UPDATE Users SET password = ? WHERE ID = ?";
        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, newPassword);
            preparedStatement.setString(2, officerID);

            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Error while updating password: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // ====================== -> set officer id <- =====================================//

    public static void setofficerid(String Officer_id) {
        CortAuthentication.officerID = Officer_id;

    }
    // ===================== -> send officerid to other class <- ===================================//

    public static String getOfficerID() {
        return officerID;
    }

}
