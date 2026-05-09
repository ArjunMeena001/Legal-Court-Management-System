package Lawyer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

import Notification.NotificationSystem;

import java.util.Objects;
import java.util.Scanner;
import java.awt.*;
import util.Databaseconnection;

public class Documentservice {
    Scanner scanner = new Scanner(System.in);
    String Documentname = null;

    public void documentViewHandler(String lawyerID) {
        int attemt = 0;
        while (attemt <= 3) {

            if (attemt == 3) {
                System.out.println("+------------------------------------------------------------+");
                System.out.println("Your limit ended!");
                System.out.println("+------------------------------------------------------------+");

                break;
            }
            System.out.println("+------------------------------------------------------------+");
            System.out.println("Enter Case ID :                                               ");

            String caseID = scanner.nextLine();
            System.out.println("+------------------------------------------------------------+");

            if (caseID.equals("exit")) {
                break;
            }

            if (isExitesCaseID(caseID, lawyerID)) {
                if (viewCaseDocuments(caseID)) {
                    while (true) {
                        System.out.println("+------------------------------------------------------------+");
                        System.out.println("| 1. View Document Image                                     |");
                        System.out.println("| 2.Verify Document                                          |");
                        System.out.println("| 3. Back                                                    |");
                        System.out.println("+------------------------------------------------------------+");
                        System.out.println("Enter choice: ");
                        String choice = scanner.nextLine();
                        if (choice.equals("exit")) {
                            break;
                        }
                        if (choice.equals("1")) {
                            int dattemt = 0;
                            while (attemt <= 3) {

                                if (dattemt == 3) {
                                    System.out
                                            .println("+------------------------------------------------------------+");
                                    System.out.println("your limit ended!");
                                    System.out
                                            .println("+------------------------------------------------------------+");

                                    break;
                                }

                                System.out.println("+------------------------------------------------------------+");
                                System.out.print("Enter Document ID :");
                                String documentID = scanner.nextLine();
                                System.out.println("+------------------------------------------------------------+");

                                if (documentID.equalsIgnoreCase("exit")) {
                                    return;
                                }
                                if (isExitesDocumentID(documentID, caseID)) {
                                    displayImage(documentID);
                                    break;
                                } else {
                                    dattemt++;
                                    System.out
                                            .println("+------------------------------------------------------------+");
                                    System.out.println("Document Id not found! ");
                                    System.out
                                            .println("+------------------------------------------------------------+");

                                }
                            }

                        } else if (choice.equals("2")) {
                            verifyDocumenthandeler(lawyerID, caseID, Documentname);

                        } else if (choice.equals("3")) {
                            break;

                        } else {
                            System.out.println("+------------------------------------------------------------+");
                            System.out.println("Incorect choice ! please enter a nuber 1 or 2");
                            System.out.println("+------------------------------------------------------------+");
                        }
                    }
                } else {
                    break;
                }
            } else {
                attemt++;
                System.out.println("+------------------------------------------------------------+");
                System.out.println("Case id not found   this lawyer id!");
                System.out.println("+------------------------------------------------------------+");

            }
        }
    }

    public void viewEvidence(String lawyerID) {

        int attemt = 0;
        while (attemt <= 3) {
            System.out.println("Enter Case ID:");
            String caseID = scanner.nextLine();

            if (caseID.equalsIgnoreCase("exit")) {
                break;
            }

            if (isExitesCaseID(caseID, lawyerID)) {
                String query = "SELECT * FROM documents WHERE document_type=? AND case_id=?";
                try (Connection connection = Databaseconnection.getConnection();
                        PreparedStatement preparedStatement = connection.prepareStatement(query)) {

                    preparedStatement.setString(1, "Evidence");
                    preparedStatement.setString(2, caseID);

                    ResultSet resultSet = preparedStatement.executeQuery();
                    if (!resultSet.isBeforeFirst()) {
                        System.out.println("No evidence found for Case ID: " + caseID);
                        return;
                    }
                    while (resultSet.next()) {
                        Documentname = resultSet.getString("document_name");
                        System.out.println("Document ID: " + resultSet.getString("document_id"));
                        System.out.println("Document Name: " + resultSet.getString("document_name"));
                       // System.out.println("Document Type: " + resultSet.getString("document_type"));
                        System.out.println("Case ID: " + resultSet.getString("case_id"));
                        System.out.println("----------------------------");
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                attemt++;
                System.out.println("+------------------------------------------------------------+");
                System.out.println("Case id not found   this lawyer id!");
                System.out.println("+------------------------------------------------------------+");
            }
        }
        System.out
                .println("+------------------------------------------------------------+");
        System.out.println("your limit ended!");
        System.out
                .println("+------------------------------------------------------------+");

    }

    public void verifyDocumenthandeler(String lawyerID, String caseID, String Documentname) {
        int count = 0;
        while (count <= 3) {

            if (count == 3) {
                System.out.println("+------------------------------------------------------------+");
                System.out.println("Your limit ended!");
                System.out.println("+------------------------------------------------------------+");
                break;
            }
            System.out.println("+------------------------------------------------------------+");
            System.out.print("Enter a Documnet ID : ");
            String documentID = scanner.nextLine();
            System.out.println("+------------------------------------------------------------+");

            if (documentID.equalsIgnoreCase("exit")) {
                break;
            }
            if (documentID.equals("0")) {
                break;
            }
            if (isExitesDocumentID(documentID, caseID)) {
                verifyDocument(documentID, lawyerID, caseID);
            } else {
                count++;
                System.out.println("+------------------------------------------------------------+");
                System.out.println("Document ID not found  this case    !");
                System.out.println("+------------------------------------------------------------+");
            }
        }
    }

    public void verifyDocument(String documentID, String lawyerID, String caseID) {
        String querySelect = "SELECT document_name, document_status FROM Documents WHERE document_id = ?";
        String queryUpdate = "UPDATE Documents SET document_status = ?, verified_by = ? WHERE document_id = ?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement selectStmt = connection.prepareStatement(querySelect);
                PreparedStatement updateStmt = connection.prepareStatement(queryUpdate)) {

            selectStmt.setString(1, documentID);
            ResultSet resultSet = selectStmt.executeQuery();

            if (resultSet.next()) {
                String documentName = resultSet.getString("document_name");
                String currentStatus = resultSet.getString("document_status");

                if (Objects.equals(currentStatus, "Verified")) {
                    System.out.println("+------------------------------------------------------------+");
                    System.out.println("This document is already verified.");
                    System.out.println("+------------------------------------------------------------+");
                    return;
                }
                if (Objects.equals(currentStatus, "Reject")) {
                    System.out.println("+------------------------------------------------------------+");
                    System.out.println("This document is already Reject.");
                    System.out.println("+------------------------------------------------------------+");
                    return;
                }

                System.out.println("+------------------------------------------------------------+");
                System.out.println("Document Name: " + documentName);
                System.out.println("Current Status: " + currentStatus);
                System.out.println("+------------------------------------------------------------+");
                System.out.println("Do you want to (1) Verify or (2) Reject ");
                System.out.println("+------------------------------------------------------------+");

                String choice = scanner.nextLine();
                System.out.println("+------------------------------------------------------------+");

                String newStatus = null;

                if (choice.equals("1")) {
                    newStatus = "Verified";
                } else if (choice.equals("2")) {
                    newStatus = "Rejected";
                    rejectAndDeleteDocument(documentID);
                } else {
                    System.out.println("+------------------------------------------------------------+");
                    System.out.println("Invalid choice. Exiting.");
                    System.out.println("+------------------------------------------------------------+");
                    return;
                }

                updateStmt.setString(1, newStatus);
                updateStmt.setString(2, lawyerID);
                updateStmt.setString(3, documentID);
                updateStmt.executeUpdate();
                System.out.println("+------------------------------------------------------------+");
                System.out.println("Document status updated successfully to: " + newStatus);
                System.out.println("+------------------------------------------------------------+");
                NotificationSystem notificationSystem = new NotificationSystem();
                String clientId = getClientIdByCaseId(caseID);
                if (clientId != null) {
                    String massage = "Your documents(ID : " + documentID + " Name: " + Documentname + " ) have been "
                            + newStatus + " by Layer ID  " + lawyerID + ". Thank you.\"";
                    notificationSystem.sendNotification(caseID, lawyerID, "Lawyer", clientId, "Client", massage);
                } else {
                    System.out.println("No client found for the given Case ID.");
                }
            } else {
                System.out.println("+------------------------------------------------------------+");
                System.out.println("No document found with the given ID.");
                System.out.println("+------------------------------------------------------------+");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getClientIdByCaseId(String caseId) {
        String query = "SELECT client_id FROM cases WHERE case_id = ?";
        String clientId = null; // Default value if no client_id is found

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, caseId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    clientId = resultSet.getString("client_id");

                } else {
                    System.out.println("No client found for Case ID: " + caseId);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return clientId;
    }

    public boolean rejectAndDeleteDocument(String documentId) {
        String deleteQuery = "DELETE FROM documents WHERE document_id = ?";
        boolean isDeleted = false;

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(deleteQuery)) {

            preparedStatement.setString(1, documentId);
            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Document with ID " + documentId + " has been deleted after rejection.");
                isDeleted = true;
            } else {
                System.out.println("No document found with ID " + documentId + ". Deletion failed.");
            }

        } catch (SQLException e) {
            System.out.println("An error occurred while deleting the document.");
            e.printStackTrace();
        }

        return isDeleted;
    }

    public boolean viewCaseDocuments(String caseID) {
        if (caseID == null || caseID.trim().isEmpty()) {
            System.out.println("+------------------------------------------------------------+");
            System.out.println("Invalid Case ID. Please provide a valid case ID.");
            System.out.println("+------------------------------------------------------------+");
            return false;
        }

        String Query = "SELECT * FROM documents WHERE case_id=?";
        try (
                Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, caseID);

            ResultSet resultSet = preparedStatement.executeQuery();

            if (!resultSet.isBeforeFirst()) {
                System.out.println("+------------------------------------------------------------+");
                System.out.println("Documents not uploaded for this case: " + caseID);
                System.out.println("+------------------------------------------------------------+");

                return false;
            }

            while (resultSet.next()) {
                System.out.println("----------------------------------------------------------------");
                System.out.println("Document ID     : " + resultSet.getString("document_id"));
                System.out.println("Document Name   : " + resultSet.getString("document_name"));
                //System.out.println("Document Type   : " + resultSet.getString("document_type"));
                System.out.println("Upload Date     : " + resultSet.getString("upload_date"));
                System.out.println("----------------------------------------------------------------");
            }
        } catch (SQLException e) {
            System.out.println("+------------------------------------------------------------+");
            System.err.println("Error executing query: " + e.getMessage());
            System.out.println("+------------------------------------------------------------+");

            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("+------------------------------------------------------------+");
            System.err.println("An unexpected error occurred: " + e.getMessage());
            System.out.println("+------------------------------------------------------------+");
            e.printStackTrace();
        }
        return true;
    }

    public void displayImage(String documentID) {
        String query = "SELECT document_name, document_image FROM Documents WHERE document_id = ?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)) {

            preparedStatement.setString(1, documentID);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                byte[] imageBytes = resultSet.getBytes("document_image");

                if (imageBytes != null) {
                    // JFrame mein image display karna
                    ImageIcon imageIcon = new ImageIcon(imageBytes);
                    JLabel imageLabel = new JLabel(imageIcon);

                    JFrame frame = new JFrame("Document Image Viewer");
                    frame.setLayout(new BorderLayout());
                    frame.add(imageLabel, BorderLayout.CENTER);
                    frame.setSize(500, 500);
                    frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                    frame.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "No image found for the specified document.");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Document not found for the given ID.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    public boolean isExitesCaseID(String caseID, String lawyerID) {
        String Query = "select case_id from cases where case_id = ? and lawyer_id=?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, caseID);
            preparedStatement.setString(2, lawyerID);

            ResultSet set = preparedStatement.executeQuery();
            if (set.next()) {
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean isExitesDocumentID(String documentID, String caseID) {
        String Query = "select document_id from documents where document_id=? and case_id=? ";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, documentID);
            preparedStatement.setString(2, caseID);

            ResultSet set = preparedStatement.executeQuery();
            if (set.next()) {
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;

    }

}
