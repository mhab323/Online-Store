package users.buyer;

import users.User;
import components.address.Address;

public class Buyer extends User {

    private Address address;

    public Buyer(int id, String username, String password, String email, String phone, Address address) {
        super(id, username, password, email, phone);
        this.address = address;
    }

    public Address getAddress() {
        return address;
    }

    @Override
    public String toString() {
        return "Buyer{" +
                super.toString() +
                "address=" + this.address.toString() +
                '}';
    }
}
