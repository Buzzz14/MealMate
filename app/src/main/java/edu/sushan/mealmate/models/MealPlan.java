package edu.sushan.mealmate.models;

public class MealPlan {
    private String id;
    private String recipeId;
    private String recipeName;
    private String mealType;
    private String date;

    // Default constructor
    public MealPlan() {}

    // Constructor to initialize the meal plan with specific details
    public MealPlan(String recipeId, String recipeName, String mealType, String date) {
        this.recipeId = recipeId;
        this.recipeName = recipeName;
        this.mealType = mealType;
        this.date = date;
    }

    // Getter and setter
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getRecipeId() { return recipeId; }
    public void setRecipeId(String recipeId) { this.recipeId = recipeId; }
    public String getRecipeName() { return recipeName; }
    public void setRecipeName(String recipeName) { this.recipeName = recipeName; }
    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
} 