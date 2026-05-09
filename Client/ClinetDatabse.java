package Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import util.Databaseconnection;

public class ClinetDatabse {
    public String checkDuplicateField(String email, String phoneNumber) {
        String query = "SELECT email, phone_number FROM ClientDetails WHERE email = ? OR phone_number = ? " +
                       "UNION " +
                       "SELECT email, contact_number AS phone_number FROM Lawyer WHERE email = ? OR contact_number = ? " +
                       "UNION " +
                       "SELECT email, contact_number AS phone_number FROM courtofficers WHERE email = ? OR contact_number = ?";
        
        boolean emailDuplicate = false;
        boolean phoneDuplicate = false;
    
        try (Connection connection = Databaseconnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, email);
            preparedStatement.setString(2, phoneNumber);
            preparedStatement.setString(3, email);
            preparedStatement.setString(4, phoneNumber);
            preparedStatement.setString(5, email);
            preparedStatement.setString(6, phoneNumber);
    
            ResultSet resultSet = preparedStatement.executeQuery();
    
            while (resultSet.next()) {
                if (email.equals(resultSet.getString("email"))) {
                    emailDuplicate = true;
                }
                if (phoneNumber.equals(resultSet.getString("phone_number"))) {
                    phoneDuplicate = true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    
        if (emailDuplicate && phoneDuplicate) {
            return "Duplicate email and phone number detected. Please check your details.";
        } else if (emailDuplicate) {
            return "Duplicate email detected. Please check your details.";
        } else if (phoneDuplicate) {
            return "Duplicate phone number detected. Please check your details.";
        } else {
            return null;
        }
    }
    

    public boolean saveUser(String ID, String fullaname, String email, String Password, String Role, String pincode) {
        String Query = "insert into Users(ID,full_name,email,Password,role,pincode) values(?,?,?,?,?,?)";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, ID);
            preparedStatement.setString(2, fullaname);
            preparedStatement.setString(3, email);
            preparedStatement.setString(4, Password);
            preparedStatement.setString(5, Role);
            preparedStatement.setString(6, pincode);

            int isdone = preparedStatement.executeUpdate();
            if (isdone > 0) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;

    }

    public boolean saveClientInfo(String client_ID, String fullname, String phonenumber, String email, String address,
            String gender) {

        String duplicateCheckResult = checkDuplicateField(email, phonenumber);
        if (duplicateCheckResult != null) {
            System.out.println("Registration failed due to the following duplicates:\n" + duplicateCheckResult);
            return false;
        }

        String query = "insert into ClientDetails(client_id,full_name,phone_number,email,address,gender) values(?,?,?,?,?,?)";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            preparedStatement.setString(1, client_ID);
            preparedStatement.setString(2, fullname);
            preparedStatement.setString(3, phonenumber);
            preparedStatement.setString(4, email);
            preparedStatement.setString(5, address);
            preparedStatement.setString(6, gender);

            int done = preparedStatement.executeUpdate();
            if (done > 0) {
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public String[] getClientInformation(String ID) {
        String Query = "select * from ClientDetails where client_id=? ";
        String[] ClientData = new String[5];
        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, ID);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) 
            {
                ClientData[0] = resultSet.getString("full_name");
                ClientData[1] = resultSet.getString("phone_number");
                ClientData[2] = resultSet.getString("email");
                ClientData[3] = resultSet.getString("address");
                ClientData[4] = resultSet.getString("gender");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ClientData;
    }

    public List<String[]> ViewCasesDetails(String ClientID) {

        List<String[]> caseDataList = new ArrayList<>();
        String Query = "SELECT * FROM cases where client_id=? ";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, ClientID);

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

    public boolean summitCase(String CaseID, String caseTitle, String caseType, String caseDescription, String clientID,
            String LaywerID) {
        // First, check if the lawyer_id exists in the users table
        if (!doesLawyerExist(LaywerID)) {
            System.out.println("Error: The specified Lawyer ID does not exist.");
            return false;
        }

        String Query = "insert into cases(case_id, case_title, case_type, description, client_id, lawyer_id) values(?,?,?,?,?,?)";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Query)) {
            preparedStatement.setString(1, CaseID);
            preparedStatement.setString(2, caseTitle);
            preparedStatement.setString(3, caseType);
            preparedStatement.setString(4, caseDescription);
            preparedStatement.setString(5, clientID);
            preparedStatement.setString(6, LaywerID);

            int done = preparedStatement.executeUpdate();
            if (done > 0) {
                System.out.println("New case summit successfully:");
                System.out.println("_________________________________________________________________\n");
                return true;
            } else {
                System.out.println("Case not submitted! Something went wrong.");
                System.out.println("_________________________________________________________________\n");
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    private boolean doesLawyerExist(String lawyerId) {
        String checkLawyerQuery = "SELECT COUNT(*) FROM users WHERE Id = ?";

        try (Connection connection = Databaseconnection.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(checkLawyerQuery)) {
            preparedStatement.setString(1, lawyerId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

}
