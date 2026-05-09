package Lawyer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.NoSuchElementException;
import java.util.Scanner;

import Main.Main;
import Security.ForgetPassword;
import Security.Loginservice;
import util.Databaseconnection;
import util.Genratorservice;
import util.Validator;
import util.Verification;

public class Authentication {

    public void startRegistration() {
        Registration registration = new Registration();
        registration.getFullname();

    }

}

class Registration {
    static String fullname;
    static String phonenumber;
    static String Email;
    static String Specialization;
    static String Experience;
    static String CertificatID;
    static String Password;
    static Double lawyerFees;

    Scanner scanner = new Scanner(System.in);
    Validator validator = new Validator();

    public void getFullname() {
        int attemptCount = 0;

        while (attemptCount < 3) {
            try {
                System.out.println("Enter your full name (First Name  Last Name):");
                String fullName = scanner.nextLine().trim();

                if (fullName.equalsIgnoreCase("exit")) {
                    System.out.println("Returning to full name input...");
                    redirectMainPage();
                    return;
                }

                if (validator.isValidFullName(fullName)) {
                    fullname = fullName;
                    System.out.println("Full name accepted!");
                    getPhoneNumber();
                    return;
                } else {
                    attemptCount++;
                    System.out.println("Invalid full name! Please enter in 'First Name Last Name' format.");
                }
            } catch (NoSuchElementException e) {
                System.out.println("Invalid input detected (Ctrl+Z or EOF)! Please try again.");
                attemptCount++;
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("An unexpected error occurred. Please try again.");
                e.printStackTrace();
                attemptCount++;
                scanner.nextLine();
            }
        }
        int retryAttemt = 0;
        while (retryAttemt <= 3) {
            System.out.println("You have exceeded the maximum attempts.");
            System.out.println("Would you like to:");
            System.out.println("1. Try Again");
            System.out.println("2. Exit to Homepage");
            System.out.print("Enter your choice: ");

            try {
                int retryChoice = scanner.nextInt();
                scanner.nextLine();

                if (retryChoice == 1) {
                    attemptCount = 0;
                    getFullname();
                } else if (retryChoice == 2) {
                    System.out.println("Redirecting to the homepage...");
                    redirectMainPage();
                } else {
                    retryAttemt++;
                    System.out.println("Invalid choice. try again...");
                }
            } catch (Exception e) {
                retryAttemt++;
                System.out.println("Invalid input! try again...");
            }
            if (retryAttemt == 3) {
                System.out.println("You have exceeded the maximum attempts.");
                redirectToDashboard();
            }
        }

    }

    public void redirectMainPage() {
        Main main = new Main();
        main.homepage();
    }

    public void redirectlawyerservice() {
        new Lawyerservice().authentication();
    }

    public void redirectToDashboard() {
        Main main = new Main();
        main.homepage();
    }

    public void getPhoneNumber() {
        int attemptCount = 0;
        final int maxAttempts = 3;

        while (attemptCount < maxAttempts) {
            try {
                System.out.println("+------------------------------------------------------------+");
                System.out.print("Enter your Phone Number (10 digits): ");
                String phoneNumber = scanner.nextLine().trim();
                System.out.println("+------------------------------------------------------------+");

                if (phoneNumber.equalsIgnoreCase("exit")) {
                    System.out.println("Returning to full name input...");
                    redirectMainPage();
                    return;
                }

                String validationMessage = validator.isValidPhoneNumber(phoneNumber);
                if (!validationMessage.equals("Valid")) {
                    attemptCount++;
                    System.out.println(validationMessage);
                    System.out.println("You have " + (maxAttempts - attemptCount) + " attempt(s) left.");
                    continue;
                }

                if (isPhoneNumberExists(phoneNumber)) {
                    attemptCount++;
                    System.out.println("Phone number already exists. Please use a different number.");
                    System.out.println("You have " + (maxAttempts - attemptCount) + " attempt(s) left.");
                    continue;
                }

                Verification verification = new Verification();
                boolean isVerified = verification.OTPverification();
                if (isVerified) {
                    phonenumber = phoneNumber;
                    System.out.println("Phone number verified successfully!");
                    getEmail();
                    return;
                } else {
                    attemptCount++;
                    System.out.println("OTP Verification Failed! Please try again.");
                    System.out.println("You have " + (maxAttempts - attemptCount) + " attempt(s) left.");
                }

            } catch (NoSuchElementException e) {
                attemptCount++;
                System.out.println("Invalid input detected! Please enter a valid phone number.");
            } catch (Exception e) {
                attemptCount++;
                System.out.println("An error occurred. Please try again!");
                e.printStackTrace();
            }

        }
        if (attemptCount >= maxAttempts) {
            int retryAttemt = 0;
            while (retryAttemt <= 3) {
                System.out.println("You have exceeded the maximum attempts.");
                System.out.println("Would you like to:");
                System.out.println("1. Try Again");
                System.out.println("2. Exit to Dashboard");
                System.out.print("Enter your choice: ");

                try {
                    int retryChoice = scanner.nextInt();
                    scanner.nextLine();

                    if (retryChoice == 1) {
                        attemptCount = 0;
                        getPhoneNumber();
                    } else if (retryChoice == 2) {
                        System.out.println("Redirecting to the dashboard...");
                        redirectMainPage();
                        return;
                    } else {
                        retryAttemt++;
                        System.out.println("Invalid choice.try again...");
                    }
                } catch (Exception e) {
                    retryAttemt++;
                    System.out.println("Invalid input! try again...");
                }
                if (retryAttemt == 3) {
                    System.out.println("You have exceeded the maximum attempts.");
                    redirectToDashboard();
                }
            }
        }
    }

    public boolean isPhoneNumberExists(String phoneNumber) {
        String query = """
                    SELECT 1 FROM lawyer WHERE contact_number = ?
                    UNION
                    SELECT 1 FROM clientdetails WHERE phone_number = ?
                    UNION
                    SELECT 1 FROM courtofficers WHERE contact_number = ?;
                """ ;

        try (Connection connection = Databaseconnection.getConnection();
               PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, phoneNumber);
            preparedStatement.setString(2, phoneNumber);
            preparedStatement.setString(3, phoneNumber);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return true;
                }
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }

    public void getEmail() {
        final int maxAttempts = 3;
        int attempts = 0;

        while (attempts < maxAttempts) {
            try {
                System.out.println("+------------------------------------------------------------+");
                System.out.print("Enter your email address: ");
                String email = scanner.nextLine().trim();
                System.out.println("+------------------------------------------------------------+");

                if (email.equalsIgnoreCase("exit")) {
                    System.out.println("Returning to phone number input...");
                    redirectMainPage();
                    break;
                }

                if (isEmailExists(email)) {
                    System.out.println("Email ID already exists! Please use a different email address.");
                    attempts++;
                    System.out.println("You have " + (maxAttempts - attempts) + " attempt(s) left.");
                    continue;
                }

                String validationMessage = validator.isvalidatEmailAddress(email);
                if ("Valid".equals(validationMessage)) {
                    Email = email;
                    System.out.println("Email verified successfully!");
                    getSpecialization();
                    return;
                } else {
                    System.out.println(validationMessage);
                    System.out.println(
                            "Hint: Use valid domain names (e.g., gmail, yahoo, outlook) and top-level domains (e.g., .com, .org, .edu).");
                }
            } catch (NoSuchElementException e) {
                System.out.println("Invalid input detected! Please enter a valid email address.");
            } catch (Exception e) {
                System.out.println("An unexpected error occurred. Please try again.");
                e.printStackTrace();
            }

            attempts++;
            if (attempts >= maxAttempts) {
                int retryAttemt = 0;
                while (retryAttemt <= 3) {
                    System.out.println("You have exceeded the maximum attempts.");
                    System.out.println("Would you like to:");
                    System.out.println("1. Try Again");
                    System.out.println("2. Exit to Dashboard");
                    System.out.print("Enter your choice: ");

                    try {
                        int choice = scanner.nextInt();
                        scanner.nextLine();

                        if (choice == 1) {
                            attempts = 0;
                            continue;
                        } else if (choice == 2) {
                            System.out.println("Redirecting to the dashboard...");
                            redirectToDashboard();
                            return;
                        } else {
                            retryAttemt++;
                            System.out.println("Invalid choice. try again...");
                        }
                    } catch (Exception e) {
                        retryAttemt++;
                        System.out.println("Invalid input! try again...");
                    }

                }
                if (retryAttemt == 3) {
                    System.out.println("You have exceeded the maximum attempts.");
                    redirectToDashboard();
                }
            }

        }
    }

    public boolean isEmailExists(String email) {
        String query = "SELECT 1 FROM Users WHERE email = ?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, email);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public void getSpecialization() {
        int attempts = 0;
        final int maxAttempts = 3;
        String[] specializationOptions = {
                "", "Criminal Law", "Civil Law", "Family Law", "Corporate Law", "Taxation Law"
        };

        while (attempts < maxAttempts) {
            System.out.println("+------------------------------------------------------------+");
            System.out.println("Choose Specialization:");
            System.out.println("1. Criminal Law   2. Civil Law   3. Family Law   4. Corporate Law   5. Taxation Law");
            System.out.println("(Press 9 to exit)");
            System.out.println("+------------------------------------------------------------+");

            try {
                System.out.print("Enter your choice (1-5): ");
                int choice = scanner.nextInt();
                scanner.nextLine();

                if (choice == 9) {
                    redirectMainPage();
                }

                if (choice >= 1 && choice <= 5) {
                    Specialization = specializationOptions[choice];
                    System.out.println("Specialization selected: " + Specialization);
                    getExpriance();
                    return;
                } else {
                    System.out.println("Invalid choice! Please select a number between 1 and 5.");
                }
            } catch (NoSuchElementException e) {
                System.out.println("Invalid input! Please enter a valid number.");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("An unexpected error occurred. Please try again.");
                e.printStackTrace();
                scanner.nextLine();
            }

            attempts++;
            if (attempts >= maxAttempts) {
                int retryAttemt = 0;
                while (retryAttemt <= 3) {
                    System.out.println("Too many invalid attempts!");
                    System.out.println("Would you like to:");
                    System.out.println("1. Try Again");
                    System.out.println("2. Exit to Dashboard");
                    System.out.print("Enter your choice: ");

                    try {
                        int retryChoice = scanner.nextInt();
                        scanner.nextLine();
                        if (retryChoice == 1) {
                            attempts = 0;
                        } else if (retryChoice == 2) {
                            System.out.println("Redirecting to dashboard...");
                            redirectMainPage();
                            return;
                        } else {
                            retryAttemt++;
                            System.out.println("Invalid choice! try again...");
                        }
                    } catch (Exception ex) {
                        retryAttemt++;
                        System.out.println("Invalid input!try again...");
                    }
                }
                if (retryAttemt == 3) {
                    System.out.println("You have exceeded the maximum attempts.");
                    redirectToDashboard();
                }
            }
        }
    }

    public void getExpriance() {
        int attempts = 0;
        final int maxAttempts = 3;

        while (attempts < maxAttempts) {
            System.out.println("+------------------------------------------------------------+");
            System.out.print("Enter your experience (in years, e.g., 2.2): ");

            try {
                String input = scanner.nextLine().trim();
                System.out.println("+------------------------------------------------------------+");

                if (input.equalsIgnoreCase("exit")) {
                    System.out.println("Returning to specialization input...");
                    redirectMainPage();
                    return;
                }

                if (input.isEmpty()) {
                    System.out.println("Experience cannot be empty! Please enter a valid number.");
                    attempts++;
                    continue;
                }

                // Validate input for decimal or integer format
                if (!input.matches("\\d+(\\.\\d+)?")) {
                    System.out.println("Invalid input! Please enter a valid number (e.g., 2.2).");
                    attempts++;
                    continue;
                }

                // Parse the input as a double
                double experienceYears = Double.parseDouble(input);

                // Validate the range of experience
                if (experienceYears < 1.0) {
                    System.out.println("Experience cannot be less than 1 year! Please enter a valid number.");
                    attempts++;
                } else if (experienceYears > 60.0) {
                    System.out.println("Experience cannot exceed 60 years! Please enter a valid number.");
                    attempts++;
                } else {
                    Experience = String.valueOf(experienceYears);
                    System.out.println("Experience recorded: " + Experience + " years");
                    getFeesInLawyer();
                    return;
                }
            } catch (NoSuchElementException e) {
                System.out.println("Invalid input! Please try again.");
                attempts++;
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("An unexpected error occurred. Please try again.");
                e.printStackTrace();
                attempts++;
            }

            if (attempts >= maxAttempts) {
                System.out.println("Maximum attempts reached! Redirecting to dashboard...");
                redirectToDashboard();
                return;
            }
        }

        if (attempts >= maxAttempts) {
            int retryAttempts = 0;
            while (retryAttempts <= 3) {
                System.out.println("You have exceeded the maximum attempts.");
                System.out.println("Would you like to:");
                System.out.println("1. Try Again");
                System.out.println("2. Exit to Dashboard");
                System.out.print("Enter your choice: ");

                try {
                    int retryChoice = scanner.nextInt();
                    scanner.nextLine();

                    if (retryChoice == 1) {
                        attempts = 0;
                        getExpriance();
                    } else if (retryChoice == 2) {
                        System.out.println("Redirecting to the dashboard...");
                        redirectMainPage();
                        return;
                    } else {
                        retryAttempts++;
                        System.out.println("Invalid choice. Try again...");
                    }
                } catch (Exception e) {
                    retryAttempts++;
                    System.out.println("Invalid input! Try again...");
                }
            }
            if (retryAttempts == 3) {
                System.out.println("You have exceeded the maximum attempts.");
                redirectToDashboard();
            }
        }
    }

    public void getFeesInLawyer() {
        final int maxAttempts = 3;
        int attempts = 0;

        Scanner scanner = new Scanner(System.in);

        try {
            while (attempts < maxAttempts) {
                System.out.println("Enter Fees (must be a positive number greater than 0):");
                String input = scanner.nextLine().trim();

                if (input.equalsIgnoreCase("exit")) {
                    return;
                }

                if (input.startsWith("0") && !input.startsWith("0.") && input.length() > 1) {
                    System.out.println(
                            "Fees cannot start with 0 unless it's a decimal (e.g., 0.5). Please enter a valid fee.");
                    attempts++;
                    continue;
                }

                try {
                    lawyerFees = Double.parseDouble(input);

                    if (lawyerFees > 0) {
                        System.out.println("Fees successfully recorded: " + lawyerFees);
                        getCertificateID();
                        return;
                    } else {
                        attempts++;
                        System.out.println("Fees must be greater than 0. Please try again.");
                    }
                } catch (NumberFormatException e) {
                    attempts++;
                    System.out.println("Invalid input. Please enter a valid positive number.");
                }

            }

            if (attempts >= maxAttempts) {
                int retryAttemt = 0;
                while (retryAttemt <= 3) {
                    System.out.println("You have exceeded the maximum attempts.");
                    System.out.println("Would you like to:");
                    System.out.println("1. Try Again");
                    System.out.println("2. Exit to Dashboard");
                    System.out.print("Enter your choice: ");

                    try {
                        int retryChoice = scanner.nextInt();
                        scanner.nextLine();

                        if (retryChoice == 1) {
                            attempts = 0;
                            getFeesInLawyer();
                        } else if (retryChoice == 2) {
                            System.out.println("Redirecting to the dashboard...");
                            redirectMainPage();
                            return;
                        } else {
                            retryAttemt++;
                            System.out.println("Invalid choice.try again...");
                        }
                    } catch (Exception e) {
                        retryAttemt++;
                        System.out.println("Invalid input! try again...");
                    }
                }
                if (retryAttemt == 3) {
                    System.out.println("You have exceeded the maximum attempts.");
                    redirectToDashboard();
                }
            }

        } finally {
            scanner.close();
        }
    }

    public void getCertificateID() {
        int attempts = 0;
        Scanner scanner = new Scanner(System.in);

        try {
            while (attempts < 3) {
                System.out.print("Enter your certificate ID: ");

                String certificateID = scanner.nextLine().trim();

                if (certificateID.equalsIgnoreCase("exit")) {
                    redirectToDashboard();
                    return;
                }

                if (certificateID.isEmpty()) {
                    System.out.println("Certificate ID cannot be empty!");
                } else if (!certificateID.matches("[A-Za-z0-9]{5,15}")) {
                    System.out.println(
                            "Invalid Certificate ID! It must be alphanumeric and between 5 and 15 characters.");
                } else {
                    CertificatID = certificateID;
                    System.out.println("Certificate ID accepted.");
                    createPassword();
                    return;
                }

                attempts++;
                if (attempts >= 3) {
                    int retryAttemt = 0;
                    while (retryAttemt <= 3) {
                        System.out.println("You have exceeded the maximum number of attempts.");
                        System.out.println("Would you like to:");
                        System.out.println("1. Try Again");
                        System.out.println("2. Exit to Dashboard");
                        System.out.print("Enter your choice: ");

                        String choice = scanner.nextLine().trim();
                        if (choice.equals("1")) {
                            attempts = 0;
                        } else if (choice.equals("2")) {
                            System.out.println("Redirecting to the dashboard...");
                            redirectToDashboard();
                            return;
                        } else {
                            retryAttemt++;
                            System.out.println("Invalid choice. try again...");
                            return;
                        }
                        if (retryAttemt == 3) {
                            System.out.println("You have exceeded the maximum attempts.");
                            redirectToDashboard();
                        }
                    }

                }
            }
        } catch (Exception e) {
            System.out.println("An error occurred. Please try again.");
            e.printStackTrace();
            redirectToDashboard();
        } finally {
            scanner.close();
        }
    }

    public void createPassword() {
        int attempts = 0;
        final int maxAttempts = 3;
        Scanner scanner = new Scanner(System.in);

        try {
            while (attempts < maxAttempts) {
                System.out.println("Enter new password ");

                String password = scanner.nextLine().trim();

                if (password.equalsIgnoreCase("exit")) {
                    System.out.println("Exiting to the dashboard...");
                    redirectToDashboard();
                    return;
                }

                if (validator.isValidPassword(password)) {
                    System.out.println("Password created successfully!");
                    Password = password;
                    createLawyer();
                    return;
                } else {
                    System.out.println("Password is invalid. Please fix the following issues:");
                    System.out.println("- Password must be between 8 and 16 characters.");
                    System.out.println("- Must contain at least one uppercase letter.");
                    System.out.println("- Must contain at least one special character (e.g., Sumit@123).");
                }

                attempts++;
                if (attempts >= maxAttempts) {
                    int retryAttemt = 0;
                    while (retryAttemt <= 3) {
                        System.out.println("You have exceeded the maximum number of attempts.");
                        System.out.println("Would you like to:");
                        System.out.println("1. Try Again");
                        System.out.println("2. Exit to Dashboard");
                        System.out.print("Enter your choice: ");

                        String choice = scanner.nextLine().trim();
                        if (choice.equals("1")) {
                            attempts = 0;
                        } else if (choice.equals("2")) {
                            System.out.println("Redirecting to the dashboard...");
                            redirectMainPage();
                            return;
                        } else {
                            retryAttemt++;
                            System.out.println("Invalid choice.try again...");
                            return;
                        }
                        if (retryAttemt == 3) {
                            System.out.println("You have exceeded the maximum attempts.");
                            redirectToDashboard();
                        }
                    }
                } else {
                    System.out.println("You have " + (maxAttempts - attempts) + " attempt(s) left.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("Invalid input. Please try again.");
        } catch (Exception e) {
            System.out.println("An unexpected error occurred. Please try again.");
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    public void createLawyer() {
        String lawyerID;
        Genratorservice generatorService = new Genratorservice();
        Lawyerdatabase lawyerDatabase = new Lawyerdatabase();
        Connection connection = null;

        try {
            connection = Databaseconnection.getConnection();
            connection.setAutoCommit(false);
            lawyerID = generatorService.IDgenrator();
            System.out.println("Your Lawyer ID: " + lawyerID);

            boolean isUserSaved = lawyerDatabase.saveUser(lawyerID, fullname, Email, Password, "lawyer");
            if (!isUserSaved) {
                throw new Exception("Failed to save user data!");
            }

            boolean isLawyerInfoSaved = lawyerDatabase.saveLawyerInfo(
                    lawyerID, fullname, Specialization, Experience, phonenumber, Email, CertificatID, lawyerFees);
            if (!isLawyerInfoSaved) {
                throw new Exception("Failed to save lawyer information!");
            }

            connection.commit();
            System.out.println("Your registration is complete successfully!");
            lawyerDashboard lawyerDashboard = new lawyerDashboard();
            lawyerDashboard.dashBoard(lawyerID);

        } catch (Exception e) {
            e.printStackTrace();
            try {
                if (connection != null) {
                    connection.rollback();
                    System.out.println("Transaction failed! All changes rolled back.");
                }
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
                System.out.println("Rollback failed!");
            }
        } finally {
            try {
                if (connection != null) {
                    connection.setAutoCommit(true);
                    connection.close();
                }
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
    }

}

class Login {

    private final Scanner scanner = new Scanner(System.in);
    private final Validator validator = new Validator();

    public void login() throws Exception {
        int idattem = 0;

        while (idattem <= 3) {
            if (idattem == 3) {
                if (idattem >= 3) {
                    int retryAttemt = 0;
                    while (retryAttemt <= 3) {
                        System.out.println("You have exceeded the maximum attempts.");
                        System.out.println("Would you like to:");
                        System.out.println("1. Try Again");
                        System.out.println("2. Exit to Dashboard");
                        System.out.print("Enter your choice: ");

                        try {
                            int retryChoice = scanner.nextInt();
                            scanner.nextLine();

                            if (retryChoice == 1) {
                                idattem = 0;
                                login();
                            } else if (retryChoice == 2) {
                                System.out.println("Redirecting to the dashboard...");
                                Lawyerservice l = new Lawyerservice();
                                l.authentication();
                                return;
                            } else {
                                retryAttemt++;
                                System.out.println("Invalid choice.try again...");
                            }
                        } catch (Exception e) {
                            retryAttemt++;
                            System.out.println("Invalid input! try again...");
                        }
                        if (retryAttemt == 3) {
                            System.out.println("You have exceeded the maximum attempts.");
                            Main m = new Main();
                            m.homepage();
                        }
                    }
                }
                System.out.println("+------------------------------------------------------------+");
                System.out.println("Your limit end !");
                System.out.println("+------------------------------------------------------------+");
                break;
            }
            System.out.println("+------------------------------------------------------------+");
            System.out.println("Enter your lawyer ID :");
            String lawyerID = scanner.nextLine();
            System.out.println("+------------------------------------------------------------+");
            if (lawyerID.equalsIgnoreCase("exit")) {
                Main main = new Main();
                main.homepage();
                break;
            }

            if (findID(lawyerID, "lawyer")) {
                int passwordCount = 0;
                while (passwordCount <= 3) {
                    if (passwordCount == 3) {
                        while (true) {
                            System.out.println("+------------------------------------------------------------+");
                            System.out.println("|Your limit ended!                                           |");
                            System.out.println("+------------------------------------------------------------+");
                            System.out.println("| 1.Forget password                                          |");
                            System.out.println("| 2.Exite                                                    |");
                            System.out.println("+------------------------------------------------------------+");
                            System.out.println("Enter Choice:");
                            String choice = scanner.nextLine();
                            System.out.println("+------------------------------------------------------------+");

                            if (choice.equals("1")) {
                                ForgetPassword forgetPassword = new ForgetPassword();
                                forgetPassword.forgetPassword(lawyerID);
                                break;
                            } else if (choice.equals("2")) {
                                break;
                            } else {
                                System.out.println("+------------------------------------------------------------+");
                                System.out.println("Incorect choice ! please enter a number 1 or 2:");
                                System.out.println("+------------------------------------------------------------+");

                            }

                        }
                    }
                    System.out.println("+------------------------------------------------------------+");
                    System.out.println("Enter your password!");
                    String Password = scanner.nextLine();
                    System.out.println("+------------------------------------------------------------+");
                    if (Password.equalsIgnoreCase("exit")) {
                        Main main = new Main();
                        main.homepage();
                        return;
                    }

                    if (validator.isValidPassword(Password)) {
                        Loginservice loginservice = new Loginservice();
                        if (loginservice.login(lawyerID, Password, "lawyer")) {
                            System.out.println("+------------------------------------------------------------+");
                            System.out.println("Login Successfully ! ");
                            System.out.println("+------------------------------------------------------------+");

                            lawyerDashboard lawyerDashboard = new lawyerDashboard();
                            lawyerDashboard.dashBoard(lawyerID);
                            return;
                        } else {
                            System.out.println("+------------------------------------------------------------+");
                            System.out.println("Login Faild ! please cheak password or ID  and Role !");
                            System.out.println("+------------------------------------------------------------+");

                            break;
                        }

                    } else {
                        passwordCount++;
                        System.out.println("+------------------------------------------------------------+");
                        System.out.println("Password is invalid. Please fix the following issues:");
                        System.out.println("( 8 and 16 characters).(one uppercase letter).");
                        System.out.println("(one special character) EX: Sumit@123");
                        System.out.println("+------------------------------------------------------------+");
                    }

                }
            } else {
                idattem++;
                System.out.println("+------------------------------------------------------------+");
                System.out.println("ID not found! ");
                System.out.println("+------------------------------------------------------------+");

            }

        }
    }

    public boolean findID(String ID, String Role) {
        String query = "SELECT * FROM users WHERE ID = ? AND role = ?";
        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, ID);
            preparedStatement.setString(2, Role);

            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next();
        } catch (SQLException e) {
            System.out.println("+------------------------------------------------------------+");
            System.out.println("Error occurred while checking ID in the database.");
            System.out.println("+------------------------------------------------------------+");
            e.printStackTrace();
            return false;
        }
    }

}
