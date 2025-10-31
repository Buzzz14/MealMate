package edu.sushan.mealmate.models;
/**
 * Represents an item in the user's shopping cart.
 */
public class CartItem {
    private String id;
    private String name;
    private String quantity;
    private String unit;
    private String userId;
    private boolean purchased;
    private String category;

    // Default constructor for Firebase
    public CartItem() {
    }

    // Constructor for initializing the cart item
    public CartItem(String name, String quantity, String unit) {
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
        this.purchased = false;
    }
    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public boolean isPurchased() { return purchased; }
    public void setPurchased(boolean purchased) { this.purchased = purchased; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
} 