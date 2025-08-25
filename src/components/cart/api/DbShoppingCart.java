package components.cart.api;
import java.sql.*;
import java.util.*;
import components.cart.CartItem;

public class DbShoppingCart {

    public static void payForBuyerCart(Connection conn, int buyerId) throws SQLException {
        String cartQuery =
                "SELECT p.product_id, p.product_name, p.product_price, sc.amount " +
                        "FROM shoppingCart_table sc " +
                        "JOIN product_table p ON sc.fk_pid = p.product_id " +
                        "WHERE sc.fk_bid = ?";

        String insertOrder = "INSERT INTO order_table (fk_bid, date, total_price) VALUES (?, ?, ?) RETURNING order_id";
        String insertBought = "INSERT INTO products_bought_table (fk_oid, product_B_name, product_B_price, product_B_Amount) VALUES (?, ?, ?, ?)";
        String clearCart = "DELETE FROM shoppingCart_table WHERE fk_bid = ?";

        conn.setAutoCommit(false);

        try (
                PreparedStatement cartStmt = conn.prepareStatement(cartQuery);
                PreparedStatement orderStmt = conn.prepareStatement(insertOrder);
                PreparedStatement boughtStmt = conn.prepareStatement(insertBought);
                PreparedStatement clearStmt = conn.prepareStatement(clearCart)
        ) {
            cartStmt.setInt(1, buyerId);
            ResultSet rs = cartStmt.executeQuery();

            List<CartItem> cartItems = new ArrayList<>();
            double totalPrice = 0.0;

            while (rs.next()) {
                String name = rs.getString("product_name");
                double price = rs.getDouble("product_price");
                int amount = rs.getInt("amount");

                CartItem item = new CartItem(name, price, amount);
                cartItems.add(item);

                totalPrice += price * amount;
            }

            if (cartItems.isEmpty()) {
                System.out.println("Cart is empty.");
                conn.rollback();
                return;
            }

            orderStmt.setInt(1, buyerId);
            orderStmt.setDate(2, new java.sql.Date(System.currentTimeMillis()));
            orderStmt.setDouble(3, totalPrice);

            ResultSet orderResult = orderStmt.executeQuery();
            int orderId = -1;
            if (orderResult.next()) {
                orderId = orderResult.getInt("order_id");
            } else {
                throw new SQLException("Failed to create order.");
            }

            for (CartItem item : cartItems) {
                boughtStmt.setInt(1, orderId);
                boughtStmt.setString(2, item.getName());
                boughtStmt.setDouble(3, item.getPrice());
                boughtStmt.setInt(4, item.getAmount());
                boughtStmt.executeUpdate();
            }

            clearStmt.setInt(1, buyerId);
            clearStmt.executeUpdate();

            conn.commit();
            System.out.println("Payment complete. Order ID: " + orderId + ", total price: ₪" + totalPrice);

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}

