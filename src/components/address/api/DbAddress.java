package components.address.api;

import users.buyer.api.DbBuyer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DbAddress {
    Connection conn;

    public DbAddress(Connection conn) {
        this.conn = conn;
    }

    public void updateAddressField(Connection conn, int userId, String column, Object value) {
        String sql = "UPDATE address_table SET " + column + " = ? WHERE fk_bid = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, value);
            ps.setInt(2, userId);
            ps.executeUpdate();
            System.out.println("Address updated successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



}
