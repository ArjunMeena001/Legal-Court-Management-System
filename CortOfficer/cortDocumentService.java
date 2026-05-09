 package CortOfficer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import java.util.Scanner;
import java.awt.*;
import util.Databaseconnection;

public class cortDocumentService {
    Scanner scanner = new Scanner(System.in);
    static String caseID = "";
    static String court_officerID = CortAuthentication.getOfficerID();

    public void documentViewHandler(String court_officerID) {
        int attempt = 0;
        while (attempt <= 3) {

            if (attempt == 3) {
                System.out.println("Your limit ended!");
                break;
            }

            System.out.println("Enter Case ID (type 'exit' to go back):");
            String caseID = scanner.nextLine();

            if (caseID.equalsIgnoreCase("exit")) {
                return;  
            }

            if (isExitesCaseID(caseID)) {
                if (viewCaseDocuments(caseID)) {
                    while (true) {
                        System.out.println("==========================================");
                        System.out.println("|               Document Menu            |");
                        System.out.println("==========================================");
                        System.out.println("|   1. View Document Image               |");
                        System.out.println("|   2. Verify Document                   |");
                        System.out.println("|   3. Go Back                           |");
                        System.out.println("==========================================");
                        System.out.print(">> Please enter your choice: ");

                        String choice = scanner.nextLine();

                        if (choice.equalsIgnoreCase("exit")) {
                            break;  
                        }

                        switch (choice) {
                            case "1":
                                handleViewDocumentImage();
                                break;
                            case "2":
                                verifyDocumenthandeler(court_officerID);
                                break;
                            case "3":
                                return;
                            default:
                                System.out.println("Incorrect choice! Please enter a valid option (1, 2, or 3).");
                                break;
                        }
                    }
                } else {
                    break;
                }
            } else {
                attempt++;
                System.out.println("Case ID not found!");
            }
        }
    }
/* ===================      Handle view Image of document    ======================================*/

    private void handleViewDocumentImage() {
        int attempt = 0;
        while (attempt <= 3) {

            if (attempt == 3) {
                System.out.println("Your limit ended!");
                break;
            }

            System.out.println("Enter Document ID (type 'exit' to go back):");
            String documentID = scanner.nextLine();

            if (documentID.equalsIgnoreCase("exit")) {
                return;  
            }

            if (isExitesDocumentID(documentID)) 
            {
                displayImage(documentID);
                break;
            } else {
                attempt++;
                System.out.println("Document ID not found!");
            }
        }
    }                         
    
    /* ===================      Verify document Handler     ======================================*/


    public void verifyDocumenthandeler(String court_officerID) {
        int count = 0;
        while (count <= 3) {

            if (count == 3) {
                System.out.println("Your limit ended!");
                break;
            }

            System.out.println("Enter a Document ID (type 'exit' to go back):");
            String documentID = scanner.nextLine();

            if (documentID.equalsIgnoreCase("exit")) {
                return;  
            }

            if (isExitesDocumentID(documentID)) {
                verifyDocument(documentID, court_officerID);
            } else {
                count++;
                System.out.println("Document ID not found!");
            }
        }
    }

/* ===================       Verify Documents   ======================================*/

    public void verifyDocument(String documentID, String court_officerID) {
        String querySelect = "SELECT document_name, document_status_by_cort FROM Documents WHERE document_id = ?";
        String queryUpdate = "UPDATE Documents SET document_status_by_cort = ?, verified_by_court = ? WHERE document_id = ?";

        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement selectStmt = connection.prepareStatement(querySelect);
             PreparedStatement updateStmt = connection.prepareStatement(queryUpdate)) {                  

            selectStmt.setString(1, documentID);
            ResultSet resultSet = selectStmt.executeQuery();

            if (resultSet.next()) {
                String documentName = resultSet.getString("document_name");
                String currentStatus = resultSet.getString("document_status_by_cort");

                if ("Verified".equalsIgnoreCase(currentStatus)) {
                    System.out.println("This document is already verified.");
                    return;
                }

                System.out.println("Document Name: " + documentName);
                System.out.println("Current Status: " + currentStatus);

                try {
                    System.out.println("Do you want to (1) Verify or (2) Reject (type 'exit' to go back):");
                    String input = scanner.nextLine();

                    if (input.equalsIgnoreCase("exit")) {
                        return;  
                    }

                    int choice = Integer.parseInt(input);

                    String newStatus = null;

                    if (choice == 1) {
                        newStatus = "Verified";
                        String caseID = getcaseID(documentID);
                        String lawyerID = getLawyerID(caseID);
                         
                        if (lawyerID != null) {
                            String message = "Document '" + documentName +" Document ID >> "+documentID+ "' has been " + newStatus + " From CourtOfficer ID >> "+CortAuthentication.getOfficerID();
                            new cortNotifications().sendNotification(caseID, court_officerID, "Court Officer", lawyerID, "Lawyer", message);
                            System.out.println("Notification sent to the lawyerID...  >>>  "+lawyerID);
                        } else {
                            System.out.println("No lawyer found for this case...\n");
                        }

                    } else if (choice == 2) {
                        newStatus = "Rejected";
                        String DocumentID=documentID;
                        String caseID = getcaseID(documentID);
                        rejectAndDeleteDocument(documentID);
                        String lawyerID = getLawyerID(caseID);
                        if (lawyerID != null) {
                            String message = "Document '" + documentName + " Document ID >> "+DocumentID+"' has been " + newStatus + " From CourtOfficer ID >> "+CortAuthentication.getOfficerID();
                            new cortNotifications().sendNotification(caseID, court_officerID, "Court Officer", lawyerID, "Lawyer", message);
                            System.out.println("Notification sent to the lawyerID...  >>>  "+lawyerID);
                        } else {
                            System.out.println("No lawyer found for this case.\n");
                        }
                    
                    } else {
                        System.out.println("Invalid choice. Exiting...\n");
                        return;
                    }

                    updateStmt.setString(1, newStatus);
                    updateStmt.setString(2, court_officerID);
                    updateStmt.setString(3, documentID);
                    updateStmt.executeUpdate();

                    System.out.println("Document status updated successfully to: " + newStatus+"\n");
                    
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input! Please enter a numeric value...\n");
                }
            } else {
                System.out.println("No document found with the given ID...\n");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
/* ===================      Reject and delete documents    ======================================*/

    public boolean rejectAndDeleteDocument(String documentId) {
        String deleteQuery = "DELETE FROM documents WHERE document_id = ?";
        boolean isDeleted = false;

        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(deleteQuery)) {

            preparedStatement.setString(1, documentId);
            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Document with ID " + documentId + " has been deleted after rejection...\n");
                isDeleted = true;
            } else {
                System.out.println("No document found with ID " + documentId + ". Deletion failed...\n");
            }

        } catch (SQLException e) {
            System.out.println("An error occurred while deleting the document.");
            e.printStackTrace();
        }

        return isDeleted;
    }

/* ===================      Show  Documents Of A Case    ======================================*/

     public boolean viewCaseDocuments(String caseID) {
        if (caseID == null || caseID.trim().isEmpty()) {
            System.out.println("Invalid Case ID. Please provide a valid case ID...\n");
            return false;
        }

        String query = "SELECT * FROM documents WHERE case_id=?";
        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, caseID);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (!resultSet.isBeforeFirst()) {
                System.out.println("Documents not uploaded for this case: " + caseID);
                return false;
            }

            while (resultSet.next()) {
                System.out.println("----------------------------------------------------------------");
                System.out.println("Document ID     : " + resultSet.getString("document_id"));
                System.out.println("Document Name   : " + resultSet.getString("document_name"));
            //    System.out.println("Document Type   : " + resultSet.getString("document_type"));
                System.out.println("Upload Date     : " + resultSet.getString("upload_date"));
                System.out.println("----------------------------------------------------------------");
            }
        } catch (SQLException e) {
            System.err.println("Error executing query: " + e.getMessage());
            e.printStackTrace();
        }
        return true;
    }

/* ===================      Display image of uploaded documents    ======================================*/


    public void displayImage(String documentID) {
        String query = "SELECT document_name, document_image FROM Documents WHERE document_id = ?";

        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, documentID);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                byte[] imageBytes = resultSet.getBytes("document_image");

                if (imageBytes != null) {
                    ImageIcon imageIcon = new ImageIcon(imageBytes);
                    JLabel imageLabel = new JLabel(imageIcon);

                    JFrame frame = new JFrame("Document Image Viewer");
                    frame.setLayout(new BorderLayout());
                    frame.add(imageLabel, BorderLayout.CENTER);
                    frame.setSize(500, 500);
                    frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                    frame.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "No image found for the specified document...\n");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Document not found for the given ID...\n");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    public boolean isExitesCaseID(String caseID) {
        String query = "SELECT case_id FROM cases WHERE case_id = ?";

        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, caseID);
            ResultSet set = preparedStatement.executeQuery();
            if (set.next()) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean isExitesDocumentID(String documentID) {
        String query = "SELECT document_id FROM documents WHERE document_id=?";

        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, documentID);
            ResultSet set = preparedStatement.executeQuery();
            if (set.next()) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

//========================= get lawyer id    ===============================//

public String getLawyerID(String caseID) {
    String query = "SELECT lawyer_id FROM Cases WHERE case_id = ?";
    
    try (Connection connection = Databaseconnection.getConnection();
         PreparedStatement preparedStatement = connection.prepareStatement(query)) {
        
        preparedStatement.setString(1, caseID);
        ResultSet resultSet = preparedStatement.executeQuery();
        
        if (resultSet.next()) {
            return resultSet.getString("lawyer_id");
        }
    } catch (SQLException e) {
        System.err.println("Error fetching lawyer ID: " + e.getMessage());
        e.printStackTrace();
    }
    return null;  
}

/* ===================    ||-     Get case id     -||    ======================================*/

public static String getcaseID(String documentID) {
    String query = "SELECT case_id FROM documents WHERE document_id= ?";
    
    try (Connection connection = Databaseconnection.getConnection();
         PreparedStatement preparedStatement = connection.prepareStatement(query)) {
        
        preparedStatement.setString(1, documentID);
        ResultSet resultSet = preparedStatement.executeQuery();
        
        if (resultSet.next()) {
            return resultSet.getString("case_id");
        }
    } catch (SQLException e) {
        System.err.println("Error fetching case ID: " + e.getMessage());
        e.printStackTrace();
    }
    return null; 
}
}

/* ===================         //                  \\      ======================================*/
