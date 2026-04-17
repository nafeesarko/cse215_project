public class Product {
    private int id;
    private String name;
    private String category;
    private double price;
    private int stock;
    private String description;
    private String emoji;

    public Product(int id, String name, String category, double price, int stock, String description, String emoji) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.description = description;
        this.emoji = emoji;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public String getDescription() { return description; }
    public String getEmoji() { return emoji; }

    public void setStock(int stock) { this.stock = stock; }
    public void setPrice(double price) { this.price = price; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return name + " - $" + String.format("%.2f", price);
    }
}
