package Main;

import java.util.NoSuchElementException;
import java.util.Scanner;

import Client.Clientservice;
import CortOfficer.CortAuthentication;
import Lawyer.Lawyerservice;

public class Main {
    public static void main(String[] args) {
        Main main = new Main();
        main.homepage();
    }

    public void homepage() {
        int attempt = 0;
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("+------------------------------------------------------------+");
                System.out.println("| Choose Role:                                               |");
                System.out.println("+------------------------------------------------------------+");
                System.out.println("| 1. Client    2. Lawyer   3. Court Officer   4. Exit        |");
                System.out.println("+------------------------------------------------------------+");

                try {
                    System.out.print("Enter your choice: ");
                    int choice = scanner.nextInt();
                    scanner.nextLine(); 

                    switch (choice) {
                        case 1:
                            Clientservice clientservice = new Clientservice();
                            clientservice.authentication();
                            return;

                        case 2:
                            Lawyerservice lawyerservice = new Lawyerservice();
                            lawyerservice.authentication();
                            return;

                        case 3:
                            CortAuthentication cortAuthentication = new CortAuthentication();
                            cortAuthentication.login();
                            return;

                        case 4:
                            System.out.println("Exiting the system. Goodbye!");
                           System.exit(0);

                        default:
                            attempt++;
                            System.out.println("Incorrect choice! Please try again.");
                    }
                } catch (NoSuchElementException e) {
                    System.out.println("Invalid input detected (Ctrl+Z or EOF)!");
                    attempt++;
                    scanner.nextLine(); 
                } catch (Exception e) {
                    System.out.println("Invalid input! Please enter a valid number.");
                    attempt++;
                    scanner.nextLine(); 
                }

                if (attempt == 3) {
                    System.out.println("Too many incorrect attempts.");
                    System.out.println("Would you like to try again or exit?");
                    System.out.println("1. Try Again   2. Exit");

                    int retryChoice;
                    while (true) {
                        try {
                            System.out.print("Enter your choice: ");
                            retryChoice = scanner.nextInt();
                            scanner.nextLine();

                            if (retryChoice == 1) {
                                attempt = 0; // Reset attempts and continue
                                break;
                            } else if (retryChoice == 2) {
                                System.out.println("Exiting the system. Goodbye!");
                                return;
                            } else {
                                System.out.println("Invalid choice. Please enter 1 or 2.");
                            }
                        } catch (Exception e) {
                            System.out.println("Invalid input! Please enter 1 or 2.");
                            scanner.nextLine(); 
                        }
                    }
                }
            }
        }
    }
}
