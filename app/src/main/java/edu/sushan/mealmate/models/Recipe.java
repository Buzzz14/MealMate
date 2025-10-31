package edu.sushan.mealmate.models;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import com.google.firebase.Timestamp;

public class Recipe {
    private String id;
    private String name;
    private String image;
    private String preparationTime;
    private String cookTime;
    private List<Object> ingredients;
    private List<String> instructions;
    private List<String> searchKeywords;
    private Timestamp createdAt;

    public static class Ingredient {
        private String name;
        private String category;
        private String quantity;
        private String unit;

        // Constructor for Ingredient
        public Ingredient() {}

        // Constructor for Ingredient from a string
        public Ingredient(String ingredientString) {
            this.name = ingredientString;
        }

        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getQuantity() { return quantity; }
        public void setQuantity(String quantity) { this.quantity = quantity; }
        public String getUnit() { return unit; }
        public void setUnit(String unit) { this.unit = unit; }
    }
    // Default constructor for the Recipe class
    public Recipe() {}

    // Converts the ingredients list (which can contain Maps or Strings) into a list of Maps
    public List<Map<String, Object>> getIngredients() {
        List<Map<String, Object>> convertedIngredients = new ArrayList<>();
        if (ingredients != null) {
            for (Object obj : ingredients) {
                if (obj instanceof Map) {  // If ingredient is already a Map
                    @SuppressWarnings("unchecked")
                    Map<String, Object> map = (Map<String, Object>) obj;
                    convertedIngredients.add(map);
                } else if (obj instanceof String) {  // If ingredient is a String (just the name)
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", obj.toString());
                    convertedIngredients.add(map);
                }
            }
        }
        return convertedIngredients;
    }
    // Setter for the ingredients list
    public void setIngredients(List<Object> ingredients) {
        this.ingredients = ingredients;
    }

    // Getters and setters for Recipe class
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public String getPreparationTime() { return preparationTime; }
    public void setPreparationTime(String preparationTime) { this.preparationTime = preparationTime; }
    public String getCookTime() { return cookTime; }
    public void setCookTime(String cookTime) { this.cookTime = cookTime; }
    public List<String> getInstructions() { return instructions; }
    public void setInstructions(List<String> instructions) { this.instructions = instructions; }
    public List<String> getSearchKeywords() { return searchKeywords; }
    public void setSearchKeywords(List<String> searchKeywords) { this.searchKeywords = searchKeywords; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
