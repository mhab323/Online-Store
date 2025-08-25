package users.seller.api;

import components.Market;
import users.seller.Seller;
import utils.ManageUtils;
import utils.Status;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SellerDB {
    private static Connection conn;

    public SellerDB(Connection conn) {
        this.conn = conn;
    }



    public static List<Seller> getAllSellers(Connection conn) {
        List<Seller> sellers = new ArrayList<>();

        String sql = "SELECT u.userid, u.username, u.upassword, u.email, u.phone_number " +
                "FROM seller_table s " +
                "INNER JOIN user_table u ON s.userid = u.userid";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int userId = rs.getInt("userid");
                String name = rs.getString("username");
                String password = rs.getString("upassword");
                String email = rs.getString("email");
                String phone = rs.getString("phone_number");

                Seller seller = new Seller(userId, name, password, email, phone);
                sellers.add(seller);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return sellers;
    }



    public Status addSellerDB(Connection conn, Seller seller) {

        final String insertUserSQL = """
        INSERT INTO user_table (username, upassword, email, phone_number)
        VALUES (?, ?, ?, ?)
        ON CONFLICT (username) DO NOTHING
        RETURNING userid
    """;

        final String getUserIdSQL = """
        SELECT userid FROM user_table WHERE username = ?
    """;

        final String insertSellerSQL = """
        INSERT INTO seller_table (userid)
        VALUES (?)
        ON CONFLICT (userid) DO NOTHING
    """;

        boolean prevAuto = true;
        try {
            prevAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);

            Integer userId = null;


            try (PreparedStatement psUser = conn.prepareStatement(insertUserSQL)) {
                psUser.setString(1, seller.getUserName());
                psUser.setString(2, seller.getPassword());
                psUser.setString(3, seller.getEmail());
                psUser.setString(4, seller.getPhone());

                try (ResultSet rs = psUser.executeQuery()) {
                    if (rs.next()) {
                        userId = rs.getInt("userid");
                    }
                }
            }


            if (userId == null) {
                try (PreparedStatement psGetId = conn.prepareStatement(getUserIdSQL)) {
                    psGetId.setString(1, seller.getUserName());
                    try (ResultSet rs = psGetId.executeQuery()) {
                        if (rs.next()) {
                            userId = rs.getInt("userid");
                        } else {
                            conn.rollback();
                            return Status.DB_INSERT_FAILURE;
                        }
                    }
                }
            }


            try (PreparedStatement psSeller = conn.prepareStatement(insertSellerSQL)) {
                psSeller.setInt(1, userId);
                psSeller.executeUpdate();
            }

            // Set seller ID to userid
            seller.setId(userId);
            conn.commit();
            return Status.SUCCESS;

        } catch (SQLException ex) {
            try { conn.rollback(); } catch (SQLException ignore) {}
            ex.printStackTrace();
            return Status.DB_INSERT_FAILURE;

        } finally {
            try { conn.setAutoCommit(prevAuto); } catch (SQLException ignore) {}
        }
    }



    public boolean isUsernameAvailable(String username) {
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

    public boolean isSeller(Connection conn, int userId) {
        String sql = "SELECT 1 FROM seller_table WHERE userid = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }



}
