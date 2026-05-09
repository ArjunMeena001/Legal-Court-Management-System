package Client;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Scanner;

import util.Databaseconnection;
import util.Validator;

public class Documentservice {
    Scanner scanner = new Scanner(System.in);

    public void uploadDocument(String ClientID) {
        String caseID;
        ArrayList<String> caseIDs = new ArrayList<>();
        int count = 0;
        int invalidAttempts = 0;
        final int maxAttempts = 3;

        String Query = "select case_id, case_title from cases where client_id=?";
        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, ClientID);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (!resultSet.isBeforeFirst()) {
                System.out.println("No case available!");
                return;
            }

            while (resultSet.next()) {
                count++;
                caseIDs.add(resultSet.getString("case_id"));
                System.out.println(count + ". " + "Case ID: " + resultSet.getString("case_id") + " Case Title: "
                        + resultSet.getString("case_title"));
            }

            if (count > 0) {
                System.out.println("Please select a case by entering the number (1-" + count + "):");

                int choice;

                while (true) {
                    try {

                        choice = scanner.nextInt();
                        scanner.nextLine();
                        System.out.println("_________________________________________________________________\n");
                        if (choice >= 1 && choice <= count) {
                            caseID = caseIDs.get(choice - 1);
                            handleCaseType(caseID);
                            break;
                        } else {
                            invalidAttempts++;
                            System.out.println("Invalid choice. Please select between 1 and " + count + ":");
                            System.out.println("_________________________________________________________________\n");

                        }
                    } catch (Exception e) {
                        invalidAttempts++;
                        System.out.println("Invalid input. Please enter a valid number:");
                        scanner.nextLine();
                    }

                    if (invalidAttempts >= maxAttempts) {
                        System.out.println("Too many invalid attempts. Redirecting to the dashboard...");
                        redirectToDashboard(ClientID);
                        return;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void redirectToDashboard(String ID) {
        System.out.println("Redirecting to the dashboard...");
        Clientservice clientservice = new Clientservice();
        clientservice.dashBoard(ID);
    }

    public void handleCaseType(String caseID) {
        String caseType = null;
        ArrayList<String> requiredDocuments = new ArrayList<>();
        String Query = "select case_type from cases where case_id =?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, caseID);
            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                caseType = resultSet.getString("case_type");
            }

            switch (caseType) {
                case "Family Law": {
                    requiredDocuments.add("Marriage Certificate");
                    requiredDocuments.add("ID Proof");
                    requiredDocuments.add("Evidence of Dispute");
                    break;
                }

                case "Civil Law": {
                    requiredDocuments.add("Land Ownership Document");
                    requiredDocuments.add("ID Proof");
                    requiredDocuments.add("Property Evidence");
                    break;
                }

                case "Criminal Law": {
                    requiredDocuments.add("FIR Copy");
                    requiredDocuments.add("Evidence");
                    requiredDocuments.add("Identity Proof");
                    break;
                }
                case "Consumer Law": {
                    requiredDocuments.add("Identity Proof");
                    requiredDocuments.add("Purchase Bill/Invoice");
                    requiredDocuments.add("Warranty Card");
                    break;
                }

                case "Environmental Law": {
                    requiredDocuments.add("Identity Proof");
                    requiredDocuments.add("Incident Report");
                    requiredDocuments.add("NGO Reports");
                    break;
                }

                default: {
                    System.out.println("Invalid case type!");
                    return;
                }
            }

            UploadDocument uploadDocument = new UploadDocument();
            uploadDocument.uploadDocument(caseID, requiredDocuments);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}

class UploadDocument {
    private static final String ClientID = null;
    Scanner scanner = new Scanner(System.in);

    String caseID;
    String documentName;
    String documentType;
    String filePath;

    public void uploadDocument(String caseid, ArrayList<String> requiredDocuments) {
        caseID = caseid;
        documentName(requiredDocuments);
    }

    public void redirectToDashboard(String ID) {
        System.out.println("Redirecting to the dashboard...");
        Clientservice clientservice = new Clientservice();
        clientservice.dashBoard(ID);
    }
    public void documentName(ArrayList<String> requiredDocuments) {
        int choice;
        int attempts = 0; // Galat input attempts ka count
        final int maxAttempts = 3; // Max galat attempts allowed
    
        while (true) {
            try {
                System.out.println("Select Document Name:");
                for (int i = 0; i < requiredDocuments.size(); i++) {
                    System.out.println((i + 1) + ". " + requiredDocuments.get(i));
                }
                System.out.println((requiredDocuments.size() + 1) + ". Verify Documents");
                System.out.println((requiredDocuments.size() + 2) + ". Rejected Documents");
                System.out.println((requiredDocuments.size() + 3) + ". Exit");
    
                System.out.print("Enter your choice: ");
                try {
                    
                
                String input = scanner.nextLine().trim();
                if (input.equalsIgnoreCase("Exit")) {
                    redirectToDashboard(ClientID);
                    return;
                }
                System.out.println("_________________________________________________________________\n");
                if (!input.matches("[0-9]+")) {
                    attempts++;
                    System.out.println("Invalid input: Numbers only! Please try again.");
                    if (attempts >= maxAttempts) {
                        System.out.println("Too many invalid attempts! Redirecting to the dashboard...");
                        redirectToDashboard(ClientID);
                        return;
                    }
                    continue;
                }
    
                choice = Integer.parseInt(input);
    
                if (choice == requiredDocuments.size() + 1) {
                    viewVerifiedDocuments(caseID);
                    continue;
                } else if (choice == requiredDocuments.size() + 2) {
                    handleRejectedDocuments(caseID, requiredDocuments);
                    continue;
                } else if (choice == requiredDocuments.size() + 3) {
                    System.out.println("Exiting...");
                    break;
                } else if (choice > 0 && choice <= requiredDocuments.size()) {
                    documentName = requiredDocuments.get(choice - 1);
                    requiredDocuments.remove(choice - 1);
                    System.out.println("You selected: " + documentName);
                    System.out.println("_________________________________________________________________\n");
                    filePath();
                    attempts = 0;
                } else {
                    attempts++;
                    System.out.println("Invalid choice. Please try again.");
                    if (attempts >= maxAttempts) {
                        System.out.println("Too many invalid attempts! Redirecting to the dashboard...");
                        redirectToDashboard(ClientID);
                        return;
                    }
                }
            } catch (Exception e) {
                attempts++;
                System.out.println("Error: Please enter a valid number.");
                if (attempts >= maxAttempts) {
                    System.out.println("Too many invalid attempts! Redirecting to the dashboard...");
                    redirectToDashboard(caseID);
                    return;
                }
            }
        } catch (Exception e) {
            attempts++;
            System.out.println("Error: Please enter a valid number.");
        }
        }
    }
    
    public void viewVerifiedDocuments(String caseID) {
        String query = "SELECT document_name, document_type, document_status FROM documents WHERE case_id = ? AND document_status = 'Verified'";
        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, caseID);
            ResultSet resultSet = preparedStatement.executeQuery();
            System.out.println("Verified Documents:\n");
            while (resultSet.next()) {
                System.out.println("Document Name: " + resultSet.getString("document_name"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void handleRejectedDocuments(String caseID, ArrayList<String> requiredDocuments) {
        String query = "SELECT document_name, document_type FROM documents WHERE case_id = ? AND document_status = 'Rejected'";
        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, caseID);
            ResultSet resultSet = preparedStatement.executeQuery();
            System.out.println("Rejected Documents:\n");
            while (resultSet.next()) {
                String rejectedDocumentName = resultSet.getString("document_name");
                System.out.println("Rejected Document: " + rejectedDocumentName);
                if (!requiredDocuments.contains(rejectedDocumentName)) {
                    requiredDocuments.add(rejectedDocumentName); // Dobara upload karne ki permission
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
   

    // public void documentType() {
    // int attempts = 0;
    // final int maxAttempts = 3;
    // String validTypes = "pdf|docx|jpeg|jpg|png";

    // while (true) {
    // System.out.println("Exit [0]\n");
    // System.out.println("Enter document type (allowed: pdf, docx, jpeg, jpg,
    // png):");
    // documentType = scanner.nextLine().trim();
    // if (documentType.equals("0")) {
    // System.out.println("Exiting the program.");
    // return; // Exit the program
    // }

    // if (documentType.matches("(?i)" + validTypes)) { // "(?i)" makes it
    // case-insensitive
    // System.out.println("_________________________________________________________________\n");
    // filePath(); // Proceed to the next step
    // break;
    // } else {
    // attempts++;
    // System.out.println("Invalid document type! Allowed types are: pdf, docx,
    // jpeg, jpg, png.");
    // System.out.println("Attempts remaining: " + (maxAttempts - attempts));

    // // Redirect to dashboard after max attempts
    // if (attempts >= maxAttempts) {
    // System.out.println("Too many invalid attempts! Redirecting to the
    // dashboard...");
    // redirectToDashboard(caseID); // Redirect to the dashboard
    // return;
    // }
    // }
    // }
    // }

    public void filePath() {
        int attempts = 0;
        final int maxAttempts = 3;

        while (true) {
            System.out.println("Enter File Path (e.g., C:/uploads/document.png):");
            filePath = scanner.nextLine().trim();
            if (filePath.equalsIgnoreCase("Exit")) {
              redirectToDashboard(ClientID);
                return;
            }
            Validator validator = new Validator();

            if (validator.validateFilePath(filePath)) {
                System.out.println("Valid file path provided.");
                DocumentDatabase database = new DocumentDatabase();
                database.uploadDocumentDatabase(caseID, documentName, documentType, filePath);
                break;
            } else {
                attempts++;
                System.out.println("Invalid file path. Please try again.");
                System.out.println("Attempts remaining: " + (maxAttempts - attempts));

                if (attempts >= maxAttempts) {
                    System.out.println("Too many invalid attempts! Redirecting to the dashboard...");
                    redirectToDashboard(caseID); // Redirect to the dashboard
                    return;
                }
            }
        }
    }

}

class DocumentDatabase {
    public boolean isDuplicateDocument(String caseID, String documentName) {
        String query = "SELECT COUNT(*) FROM documents WHERE case_id = ? AND document_name = ?";
        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, caseID);
            preparedStatement.setString(2, documentName);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

  

    public void uploadDocumentDatabase(String caseID, String documentName, String documentType, String filePath) {
        String insertQuery = "insert into documents(case_id, document_name, document_type, document_image) values(?,?,?,?)";
        String countQuery = "select count(*) from documents where case_id=?";
        String updateQuery = "update cases set document=? where case_id=?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement insertStmt = connection.prepareStatement(insertQuery);
                PreparedStatement countStmt = connection.prepareStatement(countQuery);
                PreparedStatement updateStmt = connection.prepareStatement(updateQuery);
                FileInputStream fileInputStream = new FileInputStream(filePath)) {

            insertStmt.setString(1, caseID);
            insertStmt.setString(2, documentName);
            insertStmt.setString(3, documentType);
            insertStmt.setBinaryStream(4, fileInputStream, fileInputStream.available());
            int done = insertStmt.executeUpdate();

            if (done > 0) {
                System.out.println(documentName + " uploaded successfully!");

                // Count the documents for the same case ID
                countStmt.setString(1, caseID);
                ResultSet resultSet = countStmt.executeQuery();
                int documentCount = 0;
                if (resultSet.next()) {
                    documentCount = resultSet.getInt(1);
                }

                // Update the case status if 3 or more documents are uploaded
                String status = documentCount >= 3 ? "Uploaded" : "Pending";
                updateStmt.setString(1, status);
                updateStmt.setString(2, caseID);
                updateStmt.executeUpdate();

                System.out.println("Case status updated to: " + status);
                System.out.println("_________________________________________________________________\n");
            } else {
                System.out.println("Failed to upload document!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
