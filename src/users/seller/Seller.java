package users.seller;

import users.User;
import utils.Status;

public class Seller extends User {

    public Seller(int id, String username, String password, String email, String phone) {
        super(id, username, password, email, phone);
    }

    @Override
    public String toString() {
        return "Seller{" +
                super.toString() +
                "}";
    }
}







