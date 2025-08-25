package users.api;

import users.User;
import users.seller.Seller;
import utils.Status;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DbUser {
    Connection conn;

    public DbUser(Connection conn) {this.conn = conn;}

    public Status checkPassword(Connection conn, int id, String password) {
        String sql = """
                SELECT user FROM user_table 
                WHERE userid = ? 
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Status.WRONG_PASSWORD : Status.SUCCESS;
            }catch (SQLException e){
                System.out.println(e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return Status.SUCCESS;
    }

    public static boolean isUsernameAvailable(Connection conn, String username) {
        String sql = "SELECT COUNT(*) FROM user_table WHERE username = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    return count == 0;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error while checking username: " + e.getMessage());
        }
        return false;
    }
    
    public void updateUserField(Connection conn, int userID,String column, Object value){
        String sql="UPDATE user_table SET " + column + " = ? WHERE userid = ?";

        try(PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setObject(1,value);
            ps.setInt(2, userID);
            ps.executeUpdate();
            System.out.println("User Successfully updated");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<User> getAllUsers(Connection conn) {
        List<User> users = new ArrayList<>();

        String sql = "SELECT * " +
                "FROM user_table  ";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int userId = rs.getInt("userid");
                String name = rs.getString("username");
                String password = rs.getString("upassword");
                String email = rs.getString("email");
                String phone = rs.getString("phone_number");

               User user = new User(userId, name, password, email, phone);
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }


    public static Status isUserIdExicts(Connection conn, int id) throws SQLException {
        String sql = "SELECT 1 FROM user_table WHERE user_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Status.SUCCESS;
                } else {
                    return Status.NO_USER_ID;
                }
            } catch (SQLException e) {
                return Status.NO_USER_ID;
            }
        }
    }



}
