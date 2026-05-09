package util;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Validator {

    public String isValidPhoneNumber(String phoneNumber) {
        String regex = "^[6-9]\\d{9}$";

        if (Pattern.matches(regex, phoneNumber)) {
            return "Valid";
        } else if (phoneNumber.length() != 10) {
            return "Phone number must be 10 digits long.";
        } else if (!phoneNumber.matches("\\d+")) {
            return "Phone number should contain only digits.";
        } else {
            return "Phone number must start with 6, 7, 8, or 9.";
        }
    }

    public boolean isValidPassword(String password) {
        return password.length() >= 6 &&                      
               password.matches(".*[A-Z].*") &&               
               password.matches(".*\\d.*") &&                
               password.matches(".*[@#$%^&+=!].*");          
    }
    public boolean isValidFullName(String fullName) {
       
        String regex = "^[A-Z][a-z]*\\s[A-Z][a-z]*$";
    
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(fullName);
    
        return matcher.matches();
    }
    
    

    public String isvalidatEmailAddress(String userEmail) {
        if (userEmail == null || userEmail.isEmpty()) {
            return "Email Address cannot be empty!";
        }

        String emailRegex = "^[\\w-\\.]+@(gmail|ssism|gov|google|yahoo|outlook)\\.(com|org|in|edu)$";

        if (!userEmail.matches(emailRegex)) {
            return "Invalid Email address format or domain! ";

        }
        return "Valid";
    }

    public boolean validateFilePath(String filePath) {
        File file = new File(filePath);
        if (file.exists() && file.isFile()) {
            return true;
        } else if (file.isDirectory()) {
            System.out.println("Error! The give path is a directory,not a file.");
            return false;
        } else {
            System.out.println("Error! Invalid file path or file does not exist.");
            return false;
        }
    }
}
