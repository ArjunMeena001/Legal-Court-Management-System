package Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import Main.Main;
import util.Databaseconnection;
import util.Genratorservice;
import util.Validator;
import util.Verification;

public class Authentication {
    public void startRegistration() {
        Registration registration = new Registration();
        registration.getFullname();
        Main main = new Main();
        main.homepage();

    }
}

class Registration {
    static String fullname;
    static String phonenumber;
    static String Email;
    static String address;
    static String Gender = null;
    static String newpassword;

    static String pincode;
    Scanner scanner = new Scanner(System.in);
    Validator validator = new Validator();

    public void getFullname() {
        while (true) {
            int attempts = 0;
    
            while (attempts < 3) {
                try {
                    System.out.print("Enter your full name\n");
    
                    String input = scanner.nextLine().trim();
                    System.out.println("_________________________________________________________________\n");
    
                    if (input.equalsIgnoreCase("Exit")) {
                        redirecttomain();
                        return;
                    }
    
                    if (input.isEmpty()) {
                        System.out.println("Full name cannot be empty. Please enter a valid name.");
                        System.out.println("_________________________________________________________________\n");
                        attempts++;
                        continue;
                    }
    
                    if (input.matches("^[A-Z][a-z]*\\s[A-Z][a-z]*$")) {
                        fullname = input;
                        getPhonenumber();
                        return;
                    } else {
                        System.out.println("Invalid full name! Format: First Name Last Name");
                        System.out.println("_________________________________________________________________\n");
                    }
    
                    attempts++;
                } catch (Exception e) {
                    System.out.println("An unexpected error occurred: " + e.getMessage());
                }
            }
    
            System.out.println("You have exceeded the maximum number of attempts.\n");
            int retryAttempts = 0;
    
            while (retryAttempts < 3) {
                System.out.println("[1] Try Again       [2] Exit:");
                String choice = scanner.nextLine().trim();
    
                if (choice.equals("1")) {
                    attempts = 0; 
                    break;
                } else if (choice.equals("2")) {
                    System.out.println("Exiting to the main menu.");
                    redirecttomain();
                    return;
                } else {
                    System.out.println("Invalid choice! Please type '1' to retry or '2' to exit.");
                    retryAttempts++;
                }
            }
    
            if (retryAttempts == 3) {
                System.out.println("Too many invalid attempts. Exiting to the main menu.");
                redirecttomain();
                return;
            }
        }
    }
    
    public void redirecttomain(){
        Main main = new Main();
        main.homepage();
    }

    public void getPhonenumber() throws Exception {
        while (true) {
            int attempts = 0;
    
            while (attempts < 3) {
                System.out.println("Enter your phone number:");
                phonenumber = scanner.nextLine().trim();
                System.out.println("_________________________________________________________________\n");
    
                if (phonenumber.equalsIgnoreCase("Exit")) {
                   redirecttomain();
                    return;
                }
    
                if (phonenumber.isEmpty()) {
                    System.out.println("Phone number cannot be empty. Please enter a valid phone number.");
                    System.out.println("_________________________________________________________________\n");
                    attempts++;
                    continue;
                }
    
                if (phonenumber.matches("[6-9][0-9]{9}")) {
                    if (isDuplicateField(phonenumber, "phone")) {
                        System.out.println("Duplicate phone number detected. Please use a different phone number.");
                        System.out.println("_________________________________________________________________\n");
                        attempts++;
                        continue;
                    }
                    Verification verification = new Verification();
                    if (verification.OTPverification()) {
                        getEmail();
                        return;
                    } else {
                        System.out.println("Verification Failed! Restarting phone number verification...\n");
                    }
                } else {
                    System.out.println("Invalid phone number! Please start the number with 6, 7, 8, or 9.");
                    System.out.println("_________________________________________________________________\n");
                }
    
                attempts++;
            }
    
            System.out.println("You have exceeded the maximum number of attempts.\n");
            int retryAttempts = 0;
    
            while (retryAttempts < 3) {
                System.out.println("[1] Try Again       [2] Exit:");
                String choice = scanner.nextLine().trim();
    
                if (choice.equals("1")) {
                    attempts = 0; 
                    break;
                } else if (choice.equals("2")) {
                    System.out.println("Exiting to full name entry...");
                  redirecttomain();
                    return;
                } else {
                    System.out.println("Invalid choice! Please type '1' to retry or '2' to exit.");
                    retryAttempts++;
                }
            }
    
            if (retryAttempts == 3) {
                System.out.println("Too many invalid attempts. Returning to full name entry...");
               redirecttomain();
                return;
            }
        }
    }
    

    public void getEmail() throws Exception {
        while (true) {
            int attempts = 0;
    
            while (attempts < 3) {
                System.out.println("Enter your email:");
    
                Email = scanner.nextLine().trim();
                System.out.println("_________________________________________________________________\n");
    
                if (Email.equalsIgnoreCase("Exit")) {
                    redirecttomain();
                    return;
                }
    
                if (Email.isEmpty()) {
                    System.out.println("Email cannot be empty. Please enter a valid email.");
                    System.out.println("_________________________________________________________________\n");
                    attempts++;
                    continue;
                }
    
                // Updated Regex
                if (Email.matches("^[a-z0-9._%+-]+@(gmail|ssism|yahoo|govt|google|outlook)\\.(com|org|edu|in)$")) {
                    if (isDuplicateField(Email, "email")) {
                        System.out.println("Duplicate email detected. Please use a different email.");
                        System.out.println("_________________________________________________________________\n");
                        attempts++;
                        continue;
                    }
                    String message = validator.isvalidatEmailAddress(Email);
    
                    if (message.equals("Valid")) {
                        getAdress();
                        return;
                    } else {
                        System.out.println(message);
                    }
                } else {
                    System.out.println("Invalid email!");
                    System.out.println("Domain Name        : @gmail | @ssism | @yahoo | @govt | @google | @outlook");
                    System.out.println("Top-Level Domain   : com | org | edu | in");
                    System.out.println("Example: example@gmail.com");
                    System.out.println("_________________________________________________________________\n");
                }
    
                attempts++;
            }
    
            System.out.println("You have exceeded the maximum number of attempts.\n");
            int retryAttempts = 0;
    
            while (retryAttempts < 3) {
                System.out.println("[1] Try Again       [2] Exit:");
                String choice = scanner.nextLine().trim();
    
                if (choice.equals("1")) {
                    attempts = 0;
                    break;
                } else if (choice.equals("2")) {
                    System.out.println("Exiting to phone number entry...");
                    redirecttomain();
                    return;
                } else {
                    System.out.println("Invalid choice! Please type '1' to retry or '2' to exit.");
                    retryAttempts++;
                }
            }
    
            if (retryAttempts == 3) {
                System.out.println("Too many invalid attempts. Returning to phone number entry...");
           redirecttomain();
                return;
            }
        }
    }
    


    public void getAdress() throws Exception {
        while (true) {
            int attempts = 0;
    
            while (attempts < 3) {
                System.out.println("Enter your address:");
                address = scanner.nextLine().trim();
                System.out.println("_________________________________________________________________\n");
    
                if (address.equalsIgnoreCase("Exit")) {
                    redirecttomain();
                    return;
                }
    
                if (address.isEmpty()) {
                    System.out.println("Address cannot be empty. Please enter a valid address.");
                    System.out.println("_________________________________________________________________\n");
                    attempts++;
                    continue;
                }
    
                if (address.matches("[a-zA-Z0-9\\s,]+")) {
                    getPincode();
                    return;
                } else {
                    System.out.println("Invalid address! Ensure it contains only letters, numbers, spaces, and commas.");
                    System.out.println("_________________________________________________________________\n");
                }
    
                attempts++;
            }
    
            System.out.println("You have exceeded the maximum number of attempts.\n");
            int retryAttempts = 0;
    
            while (retryAttempts < 3) {
                System.out.println("[1] Try Again       [2] Exit:");
                String choice = scanner.nextLine().trim();
    
                if (choice.equals("1")) {
                    attempts = 0;  
                    break;
                } else if (choice.equals("2")) {
                    System.out.println("Exiting to email entry...");
                    redirecttomain();
                    return;
                } else {
                    System.out.println("Invalid choice! Please type '1' to retry or '2' to exit.");
                    retryAttempts++;
                }
            }
    
            if (retryAttempts == 3) {
                System.out.println("Too many invalid attempts. Returning to email entry...");
               redirecttomain();
                return;
            }
        }
    }
    

    public void getPincode() throws Exception {
        while (true) {
            int attempts = 0;
    
            while (attempts < 3) {
                System.out.println("Enter your Pincode:");
                pincode = scanner.nextLine().trim();
                System.out.println("_________________________________________________________________\n");
    
                if (pincode.equalsIgnoreCase("Exit")) {
                    redirecttomain();
                    return;
                }
    
                if (pincode.isEmpty()) {
                    System.out.println("Pincode cannot be empty. Please enter a valid pincode.");
                    System.out.println("_________________________________________________________________\n");
                    attempts++;
                    continue;
                }
    
                if (pincode.matches("[0-9]{6}")) {
                    getGender();
                    return;  
                } else {
                    System.out.println("Invalid pincode! Ensure it contains exactly 6 digits and no special characters or letters.");
                    System.out.println("_________________________________________________________________\n");
                }
    
                attempts++;
            }
    
            System.out.println("You have exceeded the maximum number of attempts.\n");
            int retryAttempts = 0;
    
            while (retryAttempts < 3) {
                System.out.println("[1] Try Again       [2] Exit:");
                String choice = scanner.nextLine().trim();
    
                if (choice.equals("1")) {
                    attempts = 0;
                    break;
                } else if (choice.equals("2")) {
                    System.out.println("Exiting to address entry...");
                    redirecttomain();
                    return;
                } else {
                    System.out.println("Invalid choice! Please type '1' to retry or '2' to exit.");
                    retryAttempts++;
                }
            }
    
            if (retryAttempts == 3) {
                System.out.println("Too many invalid attempts. Returning to address entry...");
                redirecttomain();
                return;
            }
        }
    }
    public void getGender() throws Exception {
        while (true) {
            int attempts = 0;
    
            while (attempts < 3) {
                System.out.println("Select your gender: [1] Male      [2] Female      [3] Other");
    
                try {
                    String input = scanner.nextLine().trim();
                    System.out.println("_________________________________________________________________\n");
    
                    if (input.equalsIgnoreCase("Exit")) {
                     redirecttomain();
                        return;
                    }
    
                    if (input.isEmpty()) {
                        System.out.println("Gender selection cannot be empty. Please enter a valid choice.");
                        System.out.println("_________________________________________________________________\n");
                        attempts++;
                        continue;
                    }
    
                    if (input.matches("[1-3]")) {
                        int choice = Integer.parseInt(input);
    
                        if (choice == 1) {
                            Gender = "Male";
                        } else if (choice == 2) {
                            Gender = "Female";
                        } else if (choice == 3) {
                            Gender = "Other";
                        }
    
                        createPassword();
                        return;
                    } else {
                        System.out.println("Invalid choice! Please select 1 for Male, 2 for Female, or 3 for Other.");
                        System.out.println("_________________________________________________________________\n");
                    }
                } catch (Exception e) {
                    System.out.println("Invalid input! Please enter a valid number.");
                    System.out.println("_________________________________________________________________\n");
                }
    
                attempts++;
            }
    
            System.out.println("You have exceeded the maximum number of attempts.\n");
            int retryAttempts = 0;
    
            while (retryAttempts < 3) {
                System.out.println("[1] Try Again       [2] Exit:");
                String choice = scanner.nextLine().trim();
    
                if (choice.equals("1")) {
                    attempts = 0;  
                    break;
                } else if (choice.equals("2")) {
                    System.out.println("Exiting to pincode entry...");
                redirecttomain();
                    return;
                } 
                else {
                    System.out.println("Invalid choice! Please type '1' to retry or '2' to exit.");
                    retryAttempts++;
                }
            }
    
            if (retryAttempts == 3) {
                System.out.println("Too many invalid attempts. Returning to pincode entry...");
                redirecttomain();
                return;
            }
        }
    }
    

    public void createPassword() throws Exception {
        while (true) {
            int attempts = 0;
    
            while (attempts < 3) {
                System.out.println("Enter new password:");
                newpassword = scanner.nextLine().trim();
                System.out.println("_________________________________________________________________\n");
    
                if (newpassword.equalsIgnoreCase("Exit")) {
                    redirecttomain();
                    return;
                }
    
                if (newpassword.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{6,}$")) {
                    crateClient();
                    return;
                } else {
                    System.out.println("_________________________________________________________________\n");
                    System.out.println("Invalid password! Make sure it has:");
                    System.out.println("- At least one capital letter (A-Z)");
                    System.out.println("- At least one number (0-9)");
                    System.out.println("- At least one special character (@#$%^&+=!)");
                    System.out.println("- A minimum length of 6 characters");
                    System.out.println("Please try again.\n");
                    System.out.println("Example: Abhi@123");
                    System.out.println("_________________________________________________________________\n");
                }
    
                attempts++;
            }
    
            System.out.println("You have exceeded the maximum number of attempts.\n");
            int retryAttempts = 0;
    
            while (retryAttempts < 3) {
                System.out.println("[1] Try Again       [2] Exit:");
                String choice = scanner.nextLine().trim();
    
                if (choice.equals("1")) {
                    attempts = 0;
                    break;
                } else if (choice.equals("2")) {
                    System.out.println("Exiting to gender selection...");
                    redirecttomain();
                    return;
                } else {
                    System.out.println("Invalid choice! Please type '1' to retry or '2' to exit.");
                    retryAttempts++;
                }
            }
    
            if (retryAttempts == 3) {
                System.out.println("Too many invalid attempts. Returning to gender selection...");
                redirecttomain();
                return;
            }
        }
    }
    public boolean isDuplicateField(String value, String type) {
        String query = "";
    
        if (type.equalsIgnoreCase("email")) {
            query = "SELECT email FROM ClientDetails WHERE email = ? UNION SELECT email FROM Lawyer WHERE email = ? UNION SELECT email FROM courtofficers WHERE email = ?";
        } else if (type.equalsIgnoreCase("phone")) {
            query = "SELECT phone_number FROM ClientDetails WHERE phone_number = ? UNION SELECT contact_number AS phone_number FROM Lawyer WHERE contact_number = ? UNION SELECT contact_number AS phone_number FROM courtofficers WHERE contact_number = ?";
        }
    
        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, value);
            preparedStatement.setString(2, value);
            preparedStatement.setString(3, value);
    
            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next(); // Returns true if a duplicate exists
        } catch (SQLException e) {
            e.printStackTrace();
        }
    
        return false;
    }
    
    
    public void crateClient() {
        Genratorservice genratorservice = new Genratorservice();
        try {
            String ClientID = genratorservice.IDgenrator();
    
            System.out.println("Your Client ID :" + ClientID);
    
            ClinetDatabse clinetDatabse = new ClinetDatabse();
            if (clinetDatabse.saveUser(ClientID, fullname, Email, newpassword, "client", pincode)) {
                if (clinetDatabse.saveClientInfo(ClientID, fullname, phonenumber, Email, address, Gender)) {
                    System.out.println("Your registration successfully completed:");
                    System.out.println("_________________________________________________________________\n");
                    Clientservice clientservice = new Clientservice();
                    clientservice.dashBoard(ClientID);
                } else {
                    System.out.println("Registration failed due to duplicate fields. Please check the details");
                    System.out.println("_________________________________________________________________\n");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    
    
}

class Login {

    Scanner scanner = new Scanner(System.in);

    public void login() throws Exception {
        Clientservice clientservice = new Clientservice();
        Loginservice loginservice = new Loginservice();

        int idAttempts = 0;
        while (idAttempts < 3) {
            System.out.println("Enter your client ID:");
            String ID = scanner.nextLine();
            if (ID.equalsIgnoreCase("Exit")) {
                clientservice.authentication();
                return;
            }

            if (loginservice.isValidClientID(ID)) {
                System.out.println("Client ID is valid.");
                System.out.println("_________________________________________________________________\n");

                int passwordAttempts = 0;
                while (passwordAttempts < 3) {
                    System.out.println("Enter your Password:");
                    String password = scanner.nextLine();
                    if (password.equalsIgnoreCase("Exit")) {
                        clientservice.authentication();
                        return;
                    }

                    if (loginservice.login(ID, password, "client")) {
                        System.out.println("Login successful!");
                        System.out.println("_________________________________________________________________\n");
                        clientservice.dashBoard(ID);
                        return;
                    } else {
                        System.out.println("Login failed! Incorrect password. Try again.");
                        System.out.println("_________________________________________________________________\n");
                        passwordAttempts++;
                    }
                }

                System.out.println("Too many invalid password attempts.");
                showForgetPasswordOptions(clientservice, ID);
                return;
            } else {
                System.out.println("Invalid Client ID. Please try again.");
                System.out.println("_________________________________________________________________\n");
                idAttempts++;
            }
        }

        System.out.println("Too many invalid Client ID attempts.");
        clientservice.authentication();
    }

    private void showForgetPasswordOptions(Clientservice clientservice, String ID) throws Exception {
        int attempts = 0;
        while (attempts < 3) {
            System.out.println("Select an option:");
            System.out.println("[1] Forget Password");
            System.out.println("[2] Back");
            String option = scanner.nextLine();
            System.out.println("_________________________________________________________________\n");

            if ("1".equals(option)) {
                ForgetPassword forgetPassword = new ForgetPassword();
                forgetPassword.forgetPassword(ID);
                return;
            } else if ("2".equals(option)) {
                clientservice.authentication();
                return;
            } else {
                attempts++;
                System.out.println("Invalid option! Please enter 1 or 2 only.");
                System.out.println("Attempts left: " + (3 - attempts));
                System.out.println("_________________________________________________________________\n");
            }
        }

        System.out.println("Too many invalid attempts. Returning to authentication.");
        clientservice.authentication();
        
    }
}
