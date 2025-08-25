import api.DatabaseManager;
import components.Market;

import java.sql.SQLException;
import components.Menu;

public class Main {
    public static void main(String[] args) throws SQLException {
        DatabaseManager dbm = new DatabaseManager();
        Market market = new Market("TivTaamPlus", dbm);
        System.out.println(market);
        dbm.loadAllProducts();
        Menu.printMenu(market);
    }
}
