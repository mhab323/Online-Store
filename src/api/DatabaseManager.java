package api;

import components.address.api.DbAddress;
import components.products.Product;
import components.products.api.DbProduct;
import users.api.DbUser;
import users.buyer.api.DbBuyer;
import users.seller.api.SellerDB;
import utils.Category;
import utils.Config;

import java.sql.*;

public class DatabaseManager {
    private Connection conn;
    private SellerDB sellerdb;
    private DbBuyer dbBuyer;
    private DbProduct dbProduct;
    private DbUser dbUser;
    private DbAddress dbAddress;


    public DatabaseManager() {;
        try {
            Class.forName("org.postgresql.Driver");
            conn = DriverManager.getConnection(Config.DB_URL, Config.DB_USER, Config.DB_PASSWORD);
            this.sellerdb = new SellerDB(conn);
            this.dbProduct = new DbProduct(conn);
            this.dbBuyer = new DbBuyer(conn);
            this.dbUser = new DbUser(conn);
            this.dbAddress = new DbAddress(conn);
        } catch (ClassNotFoundException ex) {
            System.out.println("Driver not found");
        } catch (SQLException ex) {
            throw new RuntimeException("Database connection failed", ex);
        }
    }

    public Product[] loadAllProducts() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(product_id) FROM product_table");

            int productCount = 0;
            if (rs.next()) {
                productCount = rs.getInt(1);
            }

            Product[] productArr = new Product[productCount];
            int index = 0;

            Statement stmt2 = conn.createStatement();
            ResultSet rs2 = stmt2.executeQuery("SELECT * FROM product_table");

            while (rs2.next()) {
                int id = rs2.getInt("product_id");
                int sid = rs2.getInt("fk_sid");
                int stock = rs2.getInt("product_stock");
                float price = rs2.getFloat("product_price");
                String name = rs2.getString("product_name");
                boolean specialPack = rs2.getBoolean("product_sp");
                String categoryStr = rs2.getString("product_category");
                Category category = Category.valueOf(categoryStr);

                Product p = new Product(id, sid, name, price, category, stock, specialPack);
                productArr[index++] = p;
            }

            return productArr;

        } catch (SQLException e) {
            e.printStackTrace();
            return new Product[0];
        }
    }

    public SellerDB getSellerDB() {
        return sellerdb;
    }

    public DbBuyer getDbBuyer() { return  dbBuyer;}

    public DbProduct  getDbProduct (){
        return dbProduct;
    }

    public DbUser getDbUser() { return dbUser;}

    public DbAddress getDbAddress() {return dbAddress;}

    public Connection getConn() {
        return conn;
    }

    public void close() {
        try {
            if (conn != null)
                conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
