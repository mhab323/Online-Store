package components.products;

import utils.Category;
import utils.Status;

public class Product {
    private int SerialNumber;
    private int sid;
    private String name;
    private double price;
    private Category category;
    private int stock;
    private boolean specialpack;

    public Product(int SerialNumber, int sid, String name, double price, Category category,int stock,boolean spicalpack) {
        this.SerialNumber = SerialNumber;
        this.sid = sid;
        this.name = name;
        this.price = price;
        this.category = category;
        this.stock = stock;
        this.specialpack = spicalpack;

    }

    public int getSerialNumber() {return SerialNumber;}

    public int getSid() {
        return sid;
    }

    public String getName() {
        return name;
    }

    public Status setName(String name) {
        this.name = name;
        return Status.SUCCESS;
    }

    public double getPrice() {
        return price;
    }

    public Status setPrice(double price) {
        if (price > 0) {
            this.price = price;
            return Status.SUCCESS;
        }
        return Status.NEGATIVE_PRICE;
    }

    public Category getCategory() {
        return category;
    }

    public Status setCategory(Category category) {
        this.category = category;
        return Status.SUCCESS;
    }

    public int getStock() { return stock; }

    public boolean getisSpecialpack() { return specialpack; }



    public String getSummary() {
        return "Product Name: " + name + ", Price: " + price + ", Category: " + category;
    }

    @Override
    public String toString() {
        return "Product{product id=" + SerialNumber +
                ", sid=" + sid +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", category=" + category +
                ", stock=" + stock +
                ", specialpack=" + specialpack +
                '}';
    }
}
