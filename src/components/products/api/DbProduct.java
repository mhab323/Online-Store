package components.products.api;

import components.products.Product;
import utils.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DbProduct {
    private static  Connection conn;

    public DbProduct(Connection conn) {this.conn = conn; }

    public static List<Product> getAllProducts(Connection conn) {
        List<Product> products = new ArrayList<>();
        String sqlQuery = "SELECT * FROM product_table";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sqlQuery)) {

            while (rs.next()) {
                    int id = rs.getInt("product_id");
                    String name = rs.getString("product_name");
                    Double price = rs.getDouble("product_price");
                    Category cat = Category.valueOf(rs.getString("product_category"));
                    int stock = rs.getInt("product_stock");
                    boolean sp = rs.getBoolean("product_sp");
                    int sid = rs.getInt("fk_sid");
                Product p = new Product(id, sid, name, price, cat, stock, sp);
                products.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }


    public static List<Product> getProductsByCategory(Connection conn, String category) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sqlQuery =
                "SELECT *" +
                "FROM product_table WHERE product_category = ?::category";

        try(PreparedStatement stmt = conn.prepareStatement(sqlQuery))
        {
            stmt.setString(1, category.toUpperCase());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                            int id = rs.getInt("product_id");
                            String name = rs.getString("product_name");
                            Double price = rs.getDouble("product_price");
                            Category cat =  Category.valueOf(rs.getString("product_category"));
                            int stock = rs.getInt("product_stock");
                            boolean sp = rs.getBoolean("product_sp");
                            int sid = rs.getInt("fk_sid");
                    Product p = new Product(id, sid, name, price, cat, stock, sp);
                    products.add(p);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    public static void addProductToSeller(Connection conn, Product product) throws SQLException {
        String sqlQuery = "INSERT INTO product_table " +
                "(product_name, product_price, product_category, product_stock, product_sp, fk_sid) " +
                "VALUES (?, ?, ?::category, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sqlQuery)) {
            stmt.setString(1, product.getName());
            stmt.setDouble(2, product.getPrice());
            stmt.setString(3, product.getCategory().name());
            stmt.setInt(4, product.getStock());
            stmt.setBoolean(5, product.getisSpecialpack());
            stmt.setInt(6, product.getSid());

            stmt.executeUpdate();
            System.out.println("Product successfully added for seller ID " + product.getSid());
        } catch (SQLException e) {
            System.out.println("Failed to add product.");
            throw e;
        }
    }

    public static void addProductToBuyer(Connection conn, int buyerId, int productId , int amount) throws SQLException {
        String sql = "SELECT process_transaction(?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            ps.setInt(2, buyerId);
            ps.setInt(3, amount);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                boolean success = rs.getBoolean(1);
                if (success) {
                    System.out.println("Transaction completed successfully.");
                } else {
                    System.out.println("Not enough stock.");
                }
            }
        }

    }


    public void updateProductDB (Connection conn, int ProuductID, String column, Object value) throws SQLException {
        String sql;
        if (column.equals("product_category")) {
            sql = "UPDATE product_table SET product_category = ?::category WHERE product_id = ?";
        } else if (column.equals("product_stock")) {
            sql = "UPDATE product_table SET product_stock = product_stock + ? WHERE product_id = ?";
        } else {
            sql = "UPDATE product_table SET " + column + " = ? WHERE product_id = ?";
        }


        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (value instanceof String) {
                ps.setString(1, (String) value);
            } else if (value instanceof Integer) {
                ps.setInt(1, (Integer) value);
            } else if (value instanceof Double) {
                ps.setDouble(1, (Double) value);
            } else {
                System.out.println("Unsupported type.");
                return;
            }

            ps.setInt(2, ProuductID);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Product updated successfully.");
            } else {
                System.out.println("Product not found.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean isProductExists(Connection conn, int productId) {
        String sql = "SELECT 1 FROM product_table WHERE product_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    public static int getAmountOfProduct(Connection conn, int productId) throws SQLException {
        final String sql = "SELECT product_stock FROM product_table WHERE product_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("product_stock");
                }
                return -1;
            }
        }
    }

    public static List<Product> getBuyerCartProducts(Connection conn, int buyerId) {
        List<Product> cartProducts = new ArrayList<>();

        String sql =
                "SELECT p.product_id, p.product_name, p.product_price, p.product_category, " +
                        "p.product_stock, p.product_sp, p.fk_sid " +
                        "FROM shoppingCart_table sc " +
                        "JOIN product_table p ON sc.fk_pid = p.product_id " +
                        "WHERE sc.fk_bid = " + buyerId;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("product_id");
                String name = rs.getString("product_name");
                Double price = rs.getDouble("product_price");
                Category cat = Category.valueOf(rs.getString("product_category"));
                int stock = rs.getInt("product_stock");
                boolean sp = rs.getBoolean("product_sp");
                int sid = rs.getInt("fk_sid");
                Product p = new Product(id, sid, name, price, cat, stock, sp);
                cartProducts.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return cartProducts;
    }




}
