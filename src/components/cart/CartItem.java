package components.cart;

public class CartItem {
    private final String name;
    private final double price;
    private final int amount;

    public CartItem(String name, double price, int amount) {
        this.name = name;
        this.price = price;
        this.amount = amount;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getAmount() {
        return amount;
    }
}
