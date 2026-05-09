package Lawyer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import util.Databaseconnection;
public class Lawyerdatabase {

    public boolean saveUser(String ID, String fullname, String email, String Password, String Role) {
        String Query = "insert into Users(ID,full_name,email,password,role) values(?,?,?,?,?)";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, ID);
            preparedStatement.setString(2, fullname);
            preparedStatement.setString(3, email);
            preparedStatement.setString(4, Password);
            preparedStatement.setString(5, Role);

            int isdone = preparedStatement.executeUpdate();
            if (isdone > 0) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean saveLawyerInfo(String LawyerID, String fullname, String Specialization, String Experience,
            String phonenumber, String Email, String Crertificat_ID, Double Fees) {
        String Query = "insert into Lawyer(lawyer_id,full_name,specialization,experience,contact_number,email,Crertificat_ID,fees) values(?,?,?,?,?,?,?,?)";
                                                                                                                          
        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, LawyerID);
            preparedStatement.setString(2, fullname);
            preparedStatement.setString(3, Specialization);
            preparedStatement.setString(4, Experience);
            preparedStatement.setString(5, phonenumber);
            preparedStatement.setString(6, Email);
            preparedStatement.setString(7, Crertificat_ID);
            preparedStatement.setDouble(8, Fees);
                                                                                                                   
            int done = preparedStatement.executeUpdate();
            if (done > 0) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public String[] getLawyerInformation(String ID) {
        /*
         * lawyer_id, full_name, specialization, experience, contact_number, email,
         * Crertificat_ID
         */
        String Query = "select * from Lawyer where lawyer_id=? ";
        String[] LawyerData = new String[6];
        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, ID);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                LawyerData[0] = resultSet.getString("full_name");
                LawyerData[1] = resultSet.getString("specialization");
                LawyerData[2] = resultSet.getString("experience");
                LawyerData[3] = resultSet.getString("contact_number");
                LawyerData[4] = resultSet.getString("email");
                LawyerData[5] = resultSet.getString("Crertificat_ID");

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return LawyerData;
    }

    public boolean updateStatus(String caseID, String newStatus) {
        String Query = "update cases set status =? where case_id=?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, caseID);
            preparedStatement.setString(2, newStatus);

            int done = preparedStatement.executeUpdate();
            if (done > 0) {
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<String[]> ViewCasesDetails(String lawyer_id) {

        List<String[]> caseDataList = new ArrayList<>();
        String Query = "SELECT * FROM cases where lawyer_id=? ";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, lawyer_id);

            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                String[] caseData = new String[11];
                caseData[0] = resultSet.getString("case_id");
                caseData[1] = resultSet.getString("case_title");
                caseData[2] = resultSet.getString("case_type");
                caseData[3] = resultSet.getString("description");
                caseData[4] = resultSet.getString("filing_date");
                caseData[5] = resultSet.getString("status");
                caseData[6] = resultSet.getString("next_hearing_date");
                caseData[7] = resultSet.getString("client_id");
                caseData[8] = resultSet.getString("lawyer_id");
                caseData[9] = resultSet.getString("court_officer_id");
                caseData[10] = resultSet.getString("document");
                caseDataList.add(caseData);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return caseDataList;
    }

    public boolean updateCaseStatus(String caseID, String newStatus) {
        String updateQuery = "UPDATE cases SET status = ? WHERE case_id = ?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(updateQuery)) {

            preparedStatement.setString(1, newStatus);
            preparedStatement.setString(2, caseID);

            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Case status updated successfully for case ID: " + caseID);
                System.out.println("+------------------------------------------------------------+");

                return true;
            } else {
                System.out.println("No case found with ID: " + caseID);
                System.out.println("+------------------------------------------------------------+");

            }

        } catch (Exception e) {
            System.out.println("Error while updating case status.");
            System.out.println("+------------------------------------------------------------+");

            e.printStackTrace();
        }
        return false;
    }

}
