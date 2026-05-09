package util;

import java.util.Scanner;

public class Verification {
    Scanner scanner = new Scanner(System.in);

public boolean OTPverification() throws Exception {
    Genratorservice genratorservice = new Genratorservice();
    String otp = genratorservice.OTPgenrator();
    int attempts = 0;

    System.out.println("Your Verification code: " + otp); 
    while (attempts < 3) {
        System.out.println("Enter your verification code:");

        try {
            if (!scanner.hasNextLine()) {
                System.out.println("Input stream ended. Exiting OTP verification...");
                return false;
            }

            String getotp = scanner.nextLine().trim();
            System.out.println("_________________________________________________________________\n");

            if (!getotp.matches("\\d{4}")) {
                System.out.println("Invalid OTP format! OTP must be 4 numeric digits.");
            } else if (otp.equals(getotp)) {
                System.out.println("OTP Verified Successfully!");
                return true;
            } else {
                System.out.println("Incorrect OTP. Please try again.");
            }

            attempts++;
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
            return false;
        }
    }

    System.out.println("Too many failed attempts. Returning to phone number verification...");
    System.out.println("_________________________________________________________________\n");
    return false;
}

}
