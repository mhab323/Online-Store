package components;

import utils.Status;

import java.sql.SQLException;
import java.util.Scanner;
import utils.ManageInput;

public class Menu {

    private static Scanner sc = new Scanner(System.in);


    public static void printMenu(Market market) throws SQLException {
        boolean exit = false;
        while (!exit) {
            System.out.println("Menu:");
            System.out.println("0. Exit");
            System.out.println("1. Add a Seller");
            System.out.println("2. Add a Buyer");
            System.out.println("3. Add a Product to Seller");
            System.out.println("4. Add a Product to Buyer");
            System.out.println("5. Pay for Buyer's Shopping Cart");
            System.out.println("6. Display All Buyers");
            System.out.println("7. Display All Sellers");
            System.out.println("8. Display All Products from a Category");
            System.out.println("9. Edit product");
            System.out.println("10. Edit User");
            System.out.println("11. Display buyer's order history");
            System.out.print("Choose an option: ");

            int choice = getValidIntInput(sc);

            switch (choice) {
                case 0 -> exit = true;
                case 1 -> Market.addSeller(market,sc);
                case 2 -> addBuyer(market, sc);
                case 3 -> market.addProductToSeller(market, sc);
                case 4 -> market.addProductToBuyer(market, sc);
                case 5 -> market.payForBuyerCart(market, sc);
                case 6 -> market.displayAllBuyers();
                case 7 -> market.displayAllSellers();
                case 8 -> market.displayProductsByCategory(market, sc);
                case 9 -> market.editProduct(market,sc);
                case 10 -> market.editUser(market,sc);
                case 11 -> market.displayAllOrdersByBuyerID(market, sc);
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
        sc.close();
    }


    private static void addBuyer(Market market, Scanner scanner) throws SQLException {
        String userName;

        System.out.print("Enter buyer name: ");
        userName = getValidStringInput(scanner);

        System.out.print("Enter buyer password: ");
        String buyerPassword = getValidStringInput(scanner);
        System.out.print("Enter buyer email: ");
        String email = getValidStringInput(scanner);
        System.out.print("Enter buyer phone number: ");
        String phone = getValidStringInput(scanner);
        System.out.print("Enter street name: ");
        String streetName = getValidStringInput(scanner);
        System.out.print("Enter building number: ");
        int buildingNumber = getValidIntInput(scanner);
        System.out.print("Enter city: ");
        String city = getValidStringInput(scanner);
        System.out.print("Enter country: ");
        String country = getValidStringInput(scanner);

        Status response = market.addBuyer(userName, buyerPassword, email, phone, streetName, buildingNumber, city, country);

        if (response.equals(Status.SUCCESS)) {
            System.out.println("Buyer added.");
        }
        else {
            System.out.println(response);
        }
    }


    private static String getValidStringInput(Scanner scanner) {
        Status status;
        ManageInput manageInput = new ManageInput();
        do {
            String str = scanner.nextLine();
            status = manageInput.setString(str);
            if (!status.equals(Status.SUCCESS)) {
                System.out.println(status.getDescription());
            }
        } while (!status.equals(Status.SUCCESS));
        return manageInput.getStr();
    }




    public static int getValidIntInput(Scanner scanner) {
        Status status;
        ManageInput manageInput = new ManageInput();
        do {
            System.out.println("Enter a number: ");
            String num = scanner.nextLine();
            status = manageInput.setInt(num);
            if (!status.equals(Status.SUCCESS)) {
                System.out.println(status.getDescription());
            }
        } while (!status.equals(Status.SUCCESS));
        return manageInput.getNumInt();
    }
}

