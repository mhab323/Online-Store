package components;

import api.DatabaseManager;
import components.order.api.DbOrder;
import components.products.Product;
import users.User;
import users.api.DbUser;
import users.buyer.Buyer;
import users.buyer.api.DbBuyer;
import users.seller.Seller;
import users.seller.api.SellerDB;
import components.address.Address;
import utils.ManageUtils;
import utils.Status;
import components.products.api.DbProduct;
import utils.Category;
import components.cart.api.DbShoppingCart;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import static components.Menu.getValidIntInput;

public class Market {
    DatabaseManager dbm;
    private final String name;
    private final Product[] products;

    public Market(String name, DatabaseManager initializer) {
        this.name = name;
        this.dbm = initializer;
        this.products = initializer.loadAllProducts();

    }

    public String getName() {
        return name;
    }

    public Product[] getProducts() {
        return products;
    }


    public void displayAllBuyers() throws SQLException {
        List<Buyer> buyers = DbBuyer.getAllBuyers(dbm.getConn());
        if (buyers.isEmpty()) {
            System.out.println("No buyers found.");
        } else {
            for (Buyer b : buyers) {
                System.out.println(b);
            }
        }
    }

    public void displayAllSellers() {
        List<Seller> sellers = SellerDB.getAllSellers(this.dbm.getConn());
        if (sellers.isEmpty()) {
            System.out.println("No sellers found.");
        } else {
            for (Seller seller : sellers) {
                System.out.println(seller);
            }
        }
    }

    public void displayAllProducts() {
        List<Product> products = DbProduct.getAllProducts(this.dbm.getConn());
        if (products.isEmpty()) {
            System.out.println("No products available in the store.");
        }else {
            for (Product product : products) {
                System.out.println(product);
            }
        }
    }

    public void displayAllUsers()  {
        List<User> users = DbUser.getAllUsers(this.dbm.getConn());
        if (users.isEmpty()) {
            System.out.println("No users found.");
        }
        else {
            for (User user : users) {
                System.out.println(user);
            }
        }

    }

    public Status addBuyer(
                                  String username,
                                  String password,
                                  String email,
                                  String phone,
                                  String streetName,
                                  int buildingNumber,
                                  String city,
                                  String country) throws SQLException {
        Connection conn = dbm.getConn();

        if (DbUser.isUsernameAvailable(conn, username)) {
            try {
                return DbBuyer.addBuyer(conn, username, password, email, phone, new Address(streetName, buildingNumber, city, country));
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        } else {
            return Status.NAME_TAKEN;
        }
        return Status.SUCCESS;
    }


    public static void addSeller(Market market, Scanner scanner) {
        String sellerName;

        while (true) {
            System.out.print("Enter seller name: ");
            sellerName = ManageUtils.getValidStringInput(scanner);
            if (market.dbm.getSellerDB().isUsernameAvailable(sellerName)) {
                break;
            }
            System.out.println("Username already taken. Please choose a different name.");
        }

        System.out.print("Enter seller password: ");
        String sellerPassword = ManageUtils.getValidStringInput(scanner);

        System.out.print("Enter seller email: ");
        String sellerEmail = ManageUtils.getValidStringInput(scanner);

        System.out.print("Enter seller phone number: ");
        String sellerPhone = ManageUtils.getValidStringInput(scanner);

        Seller seller = new Seller(0, sellerName, sellerPassword, sellerEmail, sellerPhone);
        Status status = market.dbm.getSellerDB().addSellerDB(market.dbm.getConn(), seller);

        if (status == Status.SUCCESS) {
            System.out.println("Seller added successfully.");
        } else {
            System.out.println("Failed to add seller.");
        }
    }


    public void displayProductsByCategory(Market market, Scanner scanner) {
        System.out.println("Enter a category (CHILDREN, ELECTRICITY, OFFICE, CLOTHING, FOOD): ");
        String input = scanner.nextLine().trim().toUpperCase();

        try {
            Category category = Category.valueOf(input);
            List<Product> products = DbProduct.getProductsByCategory(this.dbm.getConn(), category.name());

            if (products.isEmpty()) {
                System.out.println("No products found in category: " + category);
            } else {
                for (Product product : products) {
                    System.out.println(product);
                }
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid category entered.");
        } catch (SQLException e) {
            System.out.println("Database error occurred.");
            e.printStackTrace();
        }
    }


    public void addProductToSeller(Market market, Scanner scanner) {
        try {
            displayAllSellers();
            System.out.print("Enter seller ID from the list above: ");
            int sid = Integer.parseInt(scanner.nextLine());

            System.out.print("Enter product name: ");
            String name = scanner.nextLine();

            System.out.print("Enter product price: ");
            double price = Double.parseDouble(scanner.nextLine());

            System.out.print("Enter product category (CHILDREN, ELECTRICITY, OFFICE, CLOTHING, FOOD): ");
            Category category = Category.valueOf(scanner.nextLine().trim().toUpperCase());

            System.out.print("Enter product stock quantity: ");
            int stock = Integer.parseInt(scanner.nextLine());

            System.out.print("Is this a special product? (true/false): ");
            boolean isSpecial = Boolean.parseBoolean(scanner.nextLine());

            Product product = new Product(0, sid, name, price, category, stock, isSpecial);

            DbProduct.addProductToSeller(this.dbm.getConn(), product);
        } catch (Exception e) {
            System.out.println("Error adding product: " + e.getMessage());
        }
    }


    public void addProductToBuyer(Market market, Scanner scanner) {
        Connection conn = dbm.getConn();
        try {
            displayAllBuyers();
            System.out.print("Enter buyer ID: ");
            int buyerId = Integer.parseInt(scanner.nextLine());

            displayAllProducts();
            System.out.print("Enter product ID to add to cart: ");
            int productId = Integer.parseInt(scanner.nextLine());

            int amount, amountInStore;

            if(DbProduct.isProductExists(conn, productId)){
                amountInStore= DbProduct.getAmountOfProduct(conn, productId);
                System.out.println("How many products you want to buy? amount:(" + amountInStore + ")");

                amount = getValidIntInput(scanner);
                DbProduct.addProductToBuyer(market.dbm.getConn(), buyerId, productId,amount);
            } else {
                System.out.println("Product does not exist.");
            }




        } catch (Exception e) {
            System.out.println("Error adding product to buyer: " + e.getMessage());
        }
    }


    public void updateProduct(Market market, Scanner scanner , Connection conn , int productId) {

        try {

            System.out.println("What do you want to update?");
            System.out.println("1. Price");
            System.out.println("2. Stock");
            System.out.println("3. Category");
            System.out.print("Enter your choice: ");
            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    System.out.print("Enter new price: ");
                    double newPrice = Double.parseDouble(scanner.nextLine());
                    market.dbm.getDbProduct().updateProductDB (conn, productId, "product_price", newPrice);
                    break;
                case 2:
                    System.out.print("Enter new stock quantity: ");
                    int newStock = Integer.parseInt(scanner.nextLine());
                    market.dbm.getDbProduct().updateProductDB(conn, productId, "product_stock", newStock);
                    break;
                case 3:
                    System.out.print("Enter new category (CHILDREN, ELECTRICITY, OFFICE, CLOTHING, FOOD): ");
                    String categoryInput = scanner.nextLine().toUpperCase();

                    try {
                        Category category = Category.valueOf(categoryInput);
                        market.dbm.getDbProduct().updateProductDB(conn, productId, "product_category", category.name());
                    } catch (IllegalArgumentException e) {
                        System.out.println("Invalid category.");
                    }
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteProduct(Market market,Connection conn,int productId) {

        try {
            if (!market.dbm.getDbProduct().isProductExists(conn, productId)) {
                System.out.println("Product not found.");
                return;
            }

            String sql = "DELETE FROM product_table WHERE product_id = ?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, productId);
                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("Product deleted successfully.");
                } else {
                    System.out.println("Product not found.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void editProduct(Market market, Scanner scanner){
        Connection conn = market.dbm.getConn();
        market.displayAllProducts();

        try{
            System.out.print("Enter Product ID to edit: ");
            int productId = Integer.parseInt(scanner.nextLine());

            if(!market.dbm.getDbProduct().isProductExists(conn,productId)){
                System.out.println("Product not found.");
                return;
            }

            System.out.println("What do you want to do?");
            System.out.println("1. Update Product");
            System.out.println("2. Delete Product");
            System.out.print("Enter your choice: ");
            int editChoice = Integer.parseInt(scanner.nextLine());

            switch (editChoice){
                case 1:
                    updateProduct(market,scanner,conn,productId);
                    break;
                case 2:
                    deleteProduct(market,conn,productId);
                    break;

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    public void editUser(Market market, Scanner scanner) {
        Connection conn = market.dbm.getConn();
        market.displayAllUsers();

        try {
            System.out.print("Enter User ID to edit: ");
            int userId = Integer.parseInt(scanner.nextLine());

            boolean isBuyer = market.dbm.getDbBuyer().isBuyer(conn, userId);
            boolean isSeller = market.dbm.getSellerDB().isSeller(conn, userId);

            if (!isBuyer && !isSeller) {
                System.out.println("User is neither buyer nor seller.");
                return;
            }

            System.out.println("What do you want to do?");
            System.out.println("1. Update user");
            System.out.println("2. Delete user");
            System.out.print("Enter your choice: ");
            int Choice = Integer.parseInt(scanner.nextLine());

            switch (Choice) {
                case 1 -> updateUser(market, scanner, conn, userId, isBuyer, isSeller);
                case 2 -> deleteUser(conn, userId, isBuyer, isSeller);
                default -> System.out.println("Invalid choice.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateUser(Market market, Scanner scanner, Connection conn, int userId, boolean isBuyer, boolean isSeller) {
        try {
            if (isBuyer) {
                System.out.println("Buyer Update Options:");
                System.out.println("1. Password");
                System.out.println("2. Email");
                System.out.println("3. Phone number");
                System.out.println("4. City");
                System.out.println("5. Street name");
                System.out.println("6. Building number");
                System.out.println("7. Country");
                System.out.print("Enter your choice: ");
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1 -> {
                        System.out.print("Enter new password: ");
                        String password = scanner.nextLine();
                        market.dbm.getDbUser().updateUserField(conn, userId, "upassword", password);
                    }
                    case 2 -> {
                        System.out.print("Enter new email: ");
                        String email = scanner.nextLine();
                        market.dbm.getDbUser().updateUserField(conn, userId, "email", email);
                    }
                    case 3 -> {
                        System.out.print("Enter new phone number: ");
                        String phone = scanner.nextLine();
                        market.dbm.getDbUser().updateUserField(conn, userId, "phone_number", phone);
                    }
                    case 4 -> {
                        System.out.print("Enter new city: ");
                        String city = scanner.nextLine();
                        market.dbm.getDbAddress().updateAddressField(conn, userId, "city", city);
                    }
                    case 5 -> {
                        System.out.print("Enter new street name: ");
                        String street = scanner.nextLine();
                        market.dbm.getDbAddress().updateAddressField(conn, userId, "street_name", street);
                    }
                    case 6 -> {
                        System.out.print("Enter new building number: ");
                        int building = Integer.parseInt(scanner.nextLine());
                        market.dbm.getDbAddress().updateAddressField(conn, userId, "building_number", building);
                    }
                    case 7 -> {
                        System.out.print("Enter new country: ");
                        String country = scanner.nextLine();
                        market.dbm.getDbAddress().updateAddressField(conn, userId, "country", country);
                    }
                    default -> System.out.println("Invalid choice.");
                }

            } else if (isSeller) {
                System.out.println("Seller Update Options:");
                System.out.println("1. Password");
                System.out.println("2. Email");
                System.out.println("3. Phone number");
                System.out.print("Enter your choice: ");
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1 -> {
                        System.out.print("Enter new password: ");
                        String password = scanner.nextLine();
                        market.dbm.getDbUser().updateUserField(conn, userId, "upassword", password);
                    }
                    case 2 -> {
                        System.out.print("Enter new email: ");
                        String email = scanner.nextLine();
                        market.dbm.getDbUser().updateUserField(conn, userId, "email", email);
                    }
                    case 3 -> {
                        System.out.print("Enter new phone number: ");
                        String phone = scanner.nextLine();
                        market.dbm.getDbUser().updateUserField(conn, userId, "phone_number", phone);
                    }
                    default -> System.out.println("Invalid choice.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteUser(Connection conn, int userId, boolean isBuyer, boolean isSeller) {
        try {
            if (isBuyer) {
                String sql = "DELETE FROM buyer_table WHERE bid = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }
            }

            if (isSeller) {
                String sql = "DELETE FROM seller_table WHERE userid = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }
            }

            String sql = "DELETE FROM user_table WHERE userid = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }

            System.out.println("User deleted successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void displayAllOrdersByBuyerID(Market market, Scanner scanner) throws SQLException {
        displayAllBuyers();
        System.out.println("enter buyer id:");
        int id = getValidIntInput(scanner);
        if(DbUser.isUserIdExicts(this.dbm.getConn(), id).equals(Status.SUCCESS));
        DbOrder.displayOrderHistoryOfBuyer(this.dbm.getConn(), id);
    }

    public void displayBuyerCartProducts(int buyerId) {
        List<Product> products = DbProduct.getBuyerCartProducts(this.dbm.getConn(), buyerId);
        if (products.isEmpty()) {
            System.out.println("No products available in the store.");
        }else {
            for (Product product : products) {
                System.out.println(product);
            }
        }
    }


    public void payForBuyerCart(Market market, Scanner scanner) {
        try {
            displayAllBuyers();
            System.out.print("Enter buyer ID to pay for their cart: ");
            int buyerId = Integer.parseInt(scanner.nextLine());

            displayBuyerCartProducts(buyerId);
            DbShoppingCart.payForBuyerCart(this.dbm.getConn(), buyerId);
        } catch (Exception e) {
            System.out.println("Error processing payment: " + e.getMessage());
        }
    }







    @Override
    public String toString() {
        return "Market{" +
                "name='" + name + '\'' +
                ", products=" + Arrays.toString(products) +
                '}';
    }
}
