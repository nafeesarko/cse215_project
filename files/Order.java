import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ArrayList;

public class Order {
    private static int nextId = 1000;
    private int orderId;
    private String username;
    private List<CartItem> items;
    private double total;
    private String date;
    private String couponUsed;

    public Order(String username, List<CartItem> items, double total, String couponUsed) {
        this.orderId = nextId++;
        this.username = username;
        this.items = new ArrayList<>(items);
        this.total = total;
        this.couponUsed = couponUsed;
        this.date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    public int getOrderId() { return orderId; }
    public String getUsername() { return username; }
    public List<CartItem> getItems() { return items; }
    public double getTotal() { return total; }
    public String getDate() { return date; }
    public String getCouponUsed() { return couponUsed; }
}
