package components.order.api;

import components.order.Order;
import components.products.Product;
import utils.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DbOrder {
    public static void displayOrderHistoryOfBuyer(Connection conn, int buyerId) throws SQLException {

        final String sql = """
        SELECT o.order_id,
               o.date,
               o.total_price,
               pb.product_b_name,
               pb.product_b_amount,
               pb.product_b_price
        FROM   order_table            AS o
        JOIN   products_bought_table  AS pb
               ON pb.fk_oid = o.order_id
        WHERE  o.fk_bid = ?
        ORDER  BY o.date, o.order_id
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, buyerId);

            try (ResultSet rs = ps.executeQuery()) {

                int currentOrder = -1;                          // track change of order
                while (rs.next()) {
                    int orderId = rs.getInt("order_id");

                    /* ---------- new order header ---------- */
                    if (orderId != currentOrder) {
                        currentOrder = orderId;

                        // blank line between orders (except before the first)
                        if (currentOrder != -1) System.out.println();

                        Date   orderDate  = rs.getDate("date");
                        var    grandTotal = rs.getBigDecimal("total_price");

                        System.out.printf("Order %d  (%s)  total ₪ %.2f%n",
                                orderId, orderDate, grandTotal);
                    }

                    /* ---------- product line ---------- */
                    String  name   = rs.getString("product_b_name");
                    int     amt    = rs.getInt("product_b_amount");
                    var     price  = rs.getBigDecimal("product_b_price");
                    var     lineTotal = price.multiply(java.math.BigDecimal.valueOf(amt));

                    System.out.printf("    %-3d × %-20s @ ₪ %-7.2f = ₪ %7.2f%n",
                            amt, name, price, lineTotal);
                }
            }
        }
    }
}
