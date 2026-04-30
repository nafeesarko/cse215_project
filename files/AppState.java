
package lab_project;

import java.util.*;

public class AppState {
    private static AppState instance;
    private List<User> users = new ArrayList<>();
    private List<Product> products = new ArrayList<>();
    private List<Order> orders = new ArrayList<>();
    private Map<String, List<CartItem>> carts = new HashMap<>();
    private User currentUser = null;

    private static final Map<String, Double> COUPONS = new HashMap<>();
    static {
        COUPONS.put("SAVE10", 0.10);
        COUPONS.put("SAVE20", 0.20);
//        COUPONS.put("", 1.0);
    }
    private AppState() {}
    public static AppState getInstance() {
        if (instance == null) instance = new AppState();
        return instance;
    }
    public void initializeSampleData() {
        // Default users
        users.add(new User("admin", "admin123", "admin@shop.com", true));
        users.add(new User("arko", "pass123", "arko@email.com", false));
        users.add(new User("mahi", "pass123", "mahi@email.com", false));
        users.add(new User("sakib", "pass123", "sakib@email.com", false));

        
        // Electronics
        products.add(new Product(1, "Wireless Headphones", "Electronics", 59.99, 15, "Premium noise-cancelling wireless headphones with 30hr battery life.", "🎧"));
        products.add(new Product(2, "Smart Watch", "Electronics", 129.99, 8, "Feature-packed smartwatch with health tracking, GPS, and notifications.", "⌚"));
        products.add(new Product(3, "Bluetooth Speaker", "Electronics", 39.99, 20, "Portable waterproof speaker with 360° surround sound.", "🔊"));
        products.add(new Product(4, "USB-C Hub", "Electronics", 29.99, 25, "7-in-1 USB-C hub with HDMI, SD card, and fast charging ports.", "💻"));
        products.add(new Product(5, "Gaming Mouse", "Electronics", 44.99, 12, "Ergonomic gaming mouse with 16000 DPI and RGB lighting.", "🖱️"));

        // Clothing
        products.add(new Product(6, "Classic T-Shirt", "Clothing", 19.99, 50, "Soft 100% cotton crew-neck t-shirt. Available in multiple sizes.", "👕"));
        products.add(new Product(7, "Denim Jacket", "Clothing", 69.99, 10, "Timeless denim jacket with a slim fit and two front pockets.", "🧥"));
        products.add(new Product(8, "Running Shoes", "Clothing", 89.99, 7, "Lightweight and breathable running shoes with cushioned soles.", "👟"));
        products.add(new Product(9, "Winter Scarf", "Clothing", 24.99, 30, "Warm knitted scarf made from premium wool blend.", "🧣"));

        // Books
        products.add(new Product(10, "Java Programming", "Books", 34.99, 18, "Comprehensive guide to Java programming from basics to advanced OOP.", "📘"));
        products.add(new Product(11, "Clean Code", "Books", 29.99, 14, "Best practices and principles for writing maintainable software.", "📗"));
        products.add(new Product(12, "The Pragmatic Programmer", "Books", 27.99, 9, "Classic guide to software craftsmanship and career development.", "📙"));

        // Food & Drink
        products.add(new Product(13, "Premium Coffee Beans", "Food & Drink", 18.99, 40, "Single-origin Arabica coffee beans, medium roast. 500g bag.", "☕"));
        products.add(new Product(14, "Dark Chocolate Box", "Food & Drink", 14.99, 35, "Assorted artisan dark chocolates, 70% cacao. 200g box.", "🍫"));
        products.add(new Product(15, "Green Tea Set", "Food & Drink", 22.99, 22, "Premium Japanese green tea collection with 5 varieties.", "🍵"));

        // Home
        products.add(new Product(16, "Desk Lamp", "Home", 32.99, 16, "LED desk lamp with adjustable brightness and USB charging port.", "🪔"));
        products.add(new Product(17, "Succulent Plant", "Home", 12.99, 28, "Easy-care succulent in a ceramic pot. Perfect for any desk or shelf.", "🌵"));
        products.add(new Product(18, "Scented Candle", "Home", 16.99, 33, "Long-burning soy wax candle with lavender and vanilla fragrance.", "🕯️"));
    }
    // --- Users ---
    public User login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username) && u.getPassword().equals(password))
                return u;
        }
        return null;
    }
    public boolean register(String username, String password, String email) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) return false;
        }
        users.add(new User(username, password, email, false));
        return true;
    }
    public List<User> getUsers() { return users; }
    public User getCurrentUser() { return currentUser; }
    public void setCurrentUser(User user) { this.currentUser = user; }
    // --- Products ---
    public List<Product> getProducts() { return products; }
    public List<Product> getProductsByCategory(String category) {
        if (category.equals("All")) return products;
        List<Product> result = new ArrayList<>();
        for (Product p : products)
            if (p.getCategory().equals(category)) result.add(p);
        return result;
    }
    public List<Product> searchProducts(String query) {
        List<Product> result = new ArrayList<>();
        String q = query.toLowerCase();
        for (Product p : products)
            if (p.getName().toLowerCase().contains(q) || p.getCategory().toLowerCase().contains(q))
                result.add(p);
        return result;
    }
    public void addProduct(Product p) { products.add(p); }
    public void removeProduct(int id) { products.removeIf(p -> p.getId() == id); }

    public int getNextProductId() {
        return products.stream().mapToInt(Product::getId).max().orElse(0) + 1;
    }
    // --- Cart ---
    public List<CartItem> getCart(String username) {
        return carts.computeIfAbsent(username, k -> new ArrayList<>());
    }
    public void addToCart(String username, Product product, int qty) {
        List<CartItem> cart = getCart(username);
        for (CartItem item : cart) {
            if (item.getProduct().getId() == product.getId()) {
                int newQty = item.getQuantity() + qty;
                if (newQty > product.getStock()) newQty = product.getStock();
                item.setQuantity(newQty);
                return;
            }
        }
        if (product.getStock() > 0)
            cart.add(new CartItem(product, Math.min(qty, product.getStock())));
    }
    public void removeFromCart(String username, int productId) {
        getCart(username).removeIf(i -> i.getProduct().getId() == productId);
    }
    public void updateCartQty(String username, int productId, int qty) {
        for (CartItem item : getCart(username)) {
            if (item.getProduct().getId() == productId) {
                if (qty <= 0) removeFromCart(username, productId);
                else item.setQuantity(Math.min(qty, item.getProduct().getStock()));
                return;
            }
        }
    }
    public void clearCart(String username) { getCart(username).clear(); }
    public double getCartTotal(String username) {
        double total = 0;
        for (CartItem item : getCart(username)) total += item.getSubtotal();
        return total;
    }
    // --- Coupons ---
    public double applyCoupon(String code) {
        return COUPONS.getOrDefault(code.toUpperCase(), -1.0);
    }
    // --- Orders ---
    public void placeOrder(String username, String couponUsed, double finalTotal) {
        List<CartItem> cart = getCart(username);
        Order order = new Order(username, cart, finalTotal, couponUsed);
        orders.add(order);
        for (CartItem item : cart)
            item.getProduct().setStock(item.getProduct().getStock() - item.getQuantity());
        clearCart(username);
    }
    public List<Order> getOrdersForUser(String username) {
        List<Order> result = new ArrayList<>();
        for (Order o : orders) if (o.getUsername().equals(username)) result.add(o);
        return result;
    }
    public List<Order> getAllOrders() { return orders; }
    public List<String> getCategories() {
        List<String> cats = new ArrayList<>();
        cats.add("All");
        Set<String> seen = new LinkedHashSet<>();
        for (Product p : products) seen.add(p.getCategory());
        cats.addAll(seen);
        return cats;
    }
}
