package users.buyer.api;

import users.buyer.Buyer;
import components.address.Address;
import utils.Status;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DbBuyer {
    private static  Connection conn;

    public DbBuyer(Connection conn) {
        this.conn = conn;
    }

    public static List<Buyer> getAllBuyers(Connection conn) throws SQLException {
        List<Buyer> buyers = new ArrayList<>();
        String sqlQuery =
                "SELECT u.userid, u.username, u.upassword, u.email, u.phone_number, " +
                        "a.street_name, a.building_number, a.city, a.country " +
                        "FROM buyer_table b " +
                        "INNER JOIN user_table u ON b.bid = u.userid " +
                        "INNER JOIN address_table a ON b.bid = a.fk_bid";

        try(Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sqlQuery)
                ){
            while(rs.next()){

                int id = rs.getInt("userid");
                String username = rs.getString("username");
                String password = rs.getString("upassword");
                String email = rs.getString("email");
                String phone = rs.getString("phone_number");

                Address a = new Address(
                        rs.getString("street_name"),
                        rs.getInt("building_number"),
                        rs.getString("city"),
                        rs.getString("country")
                );

                Buyer b = new Buyer(id, username, password, email, phone, a);
                buyers.add(b);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return buyers;
    }


    public static Status deleteBuyer(Connection conn, int id) throws SQLException {
        return Status.SUCCESS;
    }



    public static Status addBuyer( Connection conn,
                                  String username,
                                  String password,
                                  String email,
                                  String phone,
                                  Address address) throws SQLException {

        final String sql =
                "WITH new_user AS ( " +
                        "        INSERT INTO user_table (username, upassword, email, phone_number) " +
                        "        VALUES (?, ?, ?, ?) " +
                        "        RETURNING userid " +
                        "     ), new_buyer AS ( " +
                        "        INSERT INTO buyer_table (bid) " +
                        "        SELECT userid FROM new_user " +
                        "        RETURNING bid " +
                        "     ) " +
                        "INSERT INTO address_table " +
                        "        (street_name, building_number, city, country, fk_bid) " +
                        "SELECT ?, ?, ?, ?, bid " +
                        "FROM   new_buyer " +
                        "RETURNING fk_bid;";

        final boolean previousAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, email);
            ps.setString(4, phone);

            ps.setString(5, address.getStreetName());
            ps.setInt   (6, address.getBuildingNumber());
            ps.setString(7, address.getCity());
            ps.setString(8, address.getCountry());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    conn.rollback();
                    return Status.DB_INSERT_FAILURE;
                }

                int buyerId = rs.getInt(1);
                conn.commit();
                return Status.SUCCESS;
            }

        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(previousAutoCommit);
        }
    }
    public boolean isBuyer(Connection conn, int userId) {
        String sql = "SELECT 1 FROM buyer_table WHERE bid = ?";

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



    private static boolean isBuyerIdExists(Connection conn, int id) throws SQLException {
        return true;
    }
}
