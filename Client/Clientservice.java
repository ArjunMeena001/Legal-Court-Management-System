package Client;

import java.util.Scanner;
import java.util.List;
import Main.Main;
import Notification.NotificationSystem;

public class Clientservice {

    Scanner scanner = new Scanner(System.in);

    public void authentication() {
        int attempts = 0;

        System.out.println("Welcome Client!");

        while (attempts < 3) {
            System.out.println("[1] Registration ");
            System.out.println("[2] Login");
            System.out.println("[3] Back");
            System.out.print("Enter choice: ");

            try {
                
                String input = scanner.nextLine().trim();
                if (input.equalsIgnoreCase("Exit")) {
                    Main main = new Main();
                    main.homepage();
                     return;
                 }
                System.out.println("_________________________________________________________________\n");

                if (input.matches("[1-3]")) {
                    int choice = Integer.parseInt(input);

                    if (choice == 1) {
                        Authentication authentication = new Authentication();
                        authentication.startRegistration();
                        return;
                    } else if (choice == 2) {
                        Login login = new Login();
                        login.login();
                        return;
                    }
                    else if (choice == 3) {
                       Main main = new Main();
                       main.homepage();
                        return;
                    }
                } else {
                    System.out.println("Incorrect choice! Please enter either 1 or 2.");
                    System.out.println("_________________________________________________________________\n");
                    attempts++;
                }
            } catch (Exception e) {
                System.out.println("Invalid Input! Please enter a number.");
                System.out.println("_________________________________________________________________\n");
                attempts++;
            }

            if (attempts >= 3) {
                System.out.println("Too many failed attempts. Restarting the program...");
                System.out.println("_________________________________________________________________\n");
                Main main = new Main();
                main.homepage();
                return;
            }
        }
    }

    public void dashBoard(String ID) {
        ClinetDatabse clinetDatabse = new ClinetDatabse();
        String[] clientdata = clinetDatabse.getClientInformation(ID); 

        if (clientdata == null || clientdata.length == 0) {
            System.out.println("Client data not found. Returning to authentication...");
            authentication(); 
            return;
        }

        int attemptCount = 0;
        final int maxAttempts = 3;

        while (true) {
          
            System.out.println("+-------------------------------------------------+");
            System.out.println("           Welcome Client  Dash - Board          ");
            System.out.println("+-------------------------------------------------+");
            System.out.println("Client Name : " + clientdata[0]);
            System.out.println("+-------------------------------------------------+");
            System.out.println("| 1. File a New Case                              |");
            System.out.println("| 2. Upload Document                              |");
            System.out.println("| 3. Lawyer Fees                                  |");
            System.out.println("| 4. Hearing Record                               |");
            System.out.println("| 5. Notification                                 |");
            System.out.println("| 6. My Cases                                     |");
            System.out.println("| 7. LogOut                                       |");
            System.out.println("+-------------------------------------------------+\n");

            try {
                
                System.out.print("Enter your choice (1-7): ");
                String input = scanner.nextLine().trim();
                System.out.println("_________________________________________________________________\n");

                if (!input.matches("[1-7]")) {
                    attemptCount++;
                    if (attemptCount >= maxAttempts) {
                        System.out.println("Too many invalid attempts. Redirecting to login page...");
                        authentication();
                        return;
                    }
                    System.out.println("Invalid choice! Please enter a number between 1 and 6.");
                    System.out.println("Attempts left: " + (maxAttempts - attemptCount));
                    System.out.println("_________________________________________________________________\n");
                    continue;
                }

                
                int choice = Integer.parseInt(input);
                attemptCount = 0; 

                switch (choice) {
                    case 1: {
                        NewCaseFile newCaseFile = new NewCaseFile();
                        newCaseFile.casefile(ID);
                        break;
                    }
                    case 2: {
                        Documentservice documentservice = new Documentservice();
                        documentservice.uploadDocument(ID);
                        break;
                    }
                    case 3: {
                        FeePayment feePayment = new FeePayment();
                        feePayment.processPayment(ID);
                        break;
                    }
                    case 4: {
                        Hearing hearing = new Hearing();
                        hearing.showHearingDetails(ID);
                        break;
                    }
                    case 5: {
                        NotificationSystem notificationSystem = new NotificationSystem();
                        System.out.println("Fetching notifications...");
                        notificationSystem.getNotification(ID);
                        break;
                    }
                    case 6: {
                        LawyerViewCase(ID);
                        break;
                    }
                    case 7: {
                        Clientservice clientservice = new Clientservice();
                        clientservice.authentication();
                        break;
                    }
                    default: {
                        System.out.println("Incorrect choice! Try again.");
                        System.out.println("_________________________________________________________________\n");
                    }
                }
            } catch (Exception e) {
                attemptCount++;
                if (attemptCount >= maxAttempts) {
                    System.out.println("Too many invalid attempts. Redirecting to login page...");
                    authentication();  
                    return;
                }
                System.out.println("Invalid input! Please enter a valid number.");
                System.out.println("_________________________________________________________________\n");
            }
        }
    }

    public void LawyerViewCase(String ClientID) {
        ClinetDatabse clinetDatabse = new ClinetDatabse();
        try {
            List<String[]> caseDataList = clinetDatabse.ViewCasesDetails(ClientID);

            if (caseDataList.isEmpty()) {
                System.out.println("No cases found!");
            } else 
            {
                System.out.println("Your Cases:----");
                for (String[] caseData : caseDataList) {
                    System.out.println("----------------------------------------");
                    System.out.println("case_id     :  " + caseData[0]);
                    System.out.println("case_title  :  " + caseData[1]);
                    System.out.println("case_type   :  " + caseData[2]);
                    System.out.println("description :  " + caseData[3]);
                    System.out.println("filing_date :  " + caseData[4]);
                    System.out.println("status      :  " + caseData[5]);
                    System.out.println("client_id   :  " + caseData[7]);
                    System.out.println("document    :  " + caseData[10]);
                    System.out.println("----------------------------------------");
                }
            }

            while (true) {
                System.out.println("[1] Client Dashboard                [2] Logout");
                try {
                    int choice = scanner.nextInt();
                    scanner.nextLine();

                    if (choice == 1) {
                        dashBoard(ClientID);
                        break;
                    } else if (choice == 2) {
                        new Clientservice().authentication();
                        break;
                    } else {
                        System.out.println("Invalid choice! Please enter either 1 or 2.");
                    }
                } catch (Exception e) {
                    System.out.println("Invalid input! Please enter a valid number (1 or 2).");
                    scanner.nextLine(); // Consume the invalid input
                }
            }
        } catch (Exception e) {
            System.out.println("Something went wrong...");
            e.printStackTrace();
        }
    }
}
