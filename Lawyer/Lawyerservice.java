package Lawyer;
import java.util.NoSuchElementException;
import java.util.Scanner;
import Main.Main;
public class Lawyerservice {
    Scanner scanner = new Scanner(System.in);
    public void authentication() {
        int attempt = 0;
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("+------------------------------------------------------------+");
            System.out.println("|                Welcome Lawyer!                             |");
            System.out.println("+------------------------------------------------------------+");

            while (true) {
                System.out.println("+------------------------------------------------------------+");
                System.out.println("| 1.Registration      2.Login                     [0]Exit    |");
                System.out.println("+------------------------------------------------------------+");
                System.out.print("  Enter choice : ");

                try {
                    String choic = scanner.nextLine();
                    
                if (choic.equalsIgnoreCase("Exit")) {
                    Main main = new Main();
                    main.homepage();
                    return;
                 }
     
                  int choice=Integer.parseInt(choic);
                    if (choice == 0) {
                        Main main = new Main();
                        main.homepage();
                    }


                    switch (choice) {
                        case 1:
                            Authentication authentication = new Authentication();
                            authentication.startRegistration();
                            return;

                        case 2:
                            Login login = new Login();
                            login.login();
                            return;

                        default:
                            attempt++;
                            System.out.println("Invalid choice! Please enter 1, 2, or 0.");
                            break;
                    }
                } catch (NoSuchElementException e) {
                    System.out.println("Invalid input detected (Ctrl+Z or EOF)!");
                    attempt++;
                    scanner.nextLine();
                } catch (Exception e) {
                    System.out.println("Invalid Input! Please enter a valid number.");
                    attempt++;
                    scanner.nextLine();

                    if (attempt == 3) {
                        System.out.println("Too many invalid attempts.");
                        System.out.println("Would you like to:");
                        System.out.println("1. Try Again");
                        System.out.println("2. Exit");
                        System.out.print("Enter your choice: ");

                        try {
                            int retryChoice = scanner.nextInt();
                            scanner.nextLine();

                            if (retryChoice == 1) {
                                attempt = 0;
                            } else if (retryChoice == 2) {
                                System.out.println("Exiting... Goodbye!");
                                new Main();
                                Main.main(null);
                            } else {
                                System.out.println("Invalid choice. Exiting by default.");
                                return;
                            }
                        } catch (Exception E) {
                            System.out.println("Invalid input! Exiting...");
                            return;
                        }
                    }
                }
            }
        }

    }

   // public void setApproveReject() {
   //     String newStatus;
   //     Lawyerdatabase lawyerdatabase = new Lawyerdatabase();
   //     int attempts = 0;
   //     final int MAX_ATTEMPTS = 3;
//
   //     System.out.println("+------------------------------------------------------------+");
   //     System.out.println("Enter case ID to set Approve or Reject (type 'exit' to quit):");
   //     System.out.println("+------------------------------------------------------------+");
   //     String input = scanner.nextLine().trim();
//
   //     if (input.equalsIgnoreCase("exit")) {
   //         System.out.println("Exiting...");
   //         return;
   //     }
//
   //     while (attempts < MAX_ATTEMPTS) {
   //         System.out.println("+------------------------------------------------------------+");
   //         System.out.println("| Select [1] Approve   [2] Reject                   [0] Exit |");
   //         System.out.println("+------------------------------------------------------------+");
//
   //         try {
   //             int choice = scanner.nextInt();
   //             scanner.nextLine();
//
   //             if (choice == 0) {
   //                 System.out.println("Exiting...");
   //                 return;
   //             }
//
   //             if (choice == 1) {
   //                 newStatus = "Approve";
   //                 if (lawyerdatabase.updateStatus(input, newStatus)) {
   //                     System.out.println("Case status updated to 'Approve' successfully!");
   //                 } else {
   //                     System.out.println("Failed to update case status.");
   //                 }
   //                 break;
   //             } else if (choice == 2) {
   //                 newStatus = "Reject";
   //                 if (lawyerdatabase.updateStatus(input, newStatus)) {
   //                     System.out.println("Case status updated to 'Reject' successfully!");
   //                 } else {
   //                     System.out.println("Failed to update case status.");
   //                 }
   //                 break;
   //             } else {
   //                 attempts++;
   //                 System.out.println("Incorrect choice! Attempts left: " + (MAX_ATTEMPTS - attempts));
   //                 System.out.println("+------------------------------------------------------------+");
   //             }
//
   //         } catch (Exception e) {
   //             attempts++;
   //             System.out.println("Invalid input! Please enter a number. Attempts left: " + (MAX_ATTEMPTS - attempts));
   //             System.out.println("+------------------------------------------------------------+");
   //             scanner.nextLine();
   //         }
//
   //         if (attempts >= MAX_ATTEMPTS) {
   //             System.out.println("Maximum attempts reached. Please try again later.");
   //             return;
   //         }
   //     }
   // }
}