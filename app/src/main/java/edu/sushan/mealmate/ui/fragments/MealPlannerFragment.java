package edu.sushan.mealmate.ui.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.adapters.MealPlanAdapter;
import edu.sushan.mealmate.models.MealPlan;
import edu.sushan.mealmate.models.Recipe;
import edu.sushan.mealmate.models.CartItem;

public class MealPlannerFragment extends Fragment implements MealPlanAdapter.OnMealPlanActionListener {

    private CalendarView calendarView;
    private RecyclerView rvMeals;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String selectedDate;
    private MealPlanAdapter adapter;
    private Map<String, List<MealPlan>> currentMeals;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_meal_planner, container, false);

        initializeViews(view);
        setupCalendar();

        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        loadMealsForDate(selectedDate);

        return view;
    }

    // Initialize UI components and Firebase instances
    private void initializeViews(View view) {
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        calendarView = view.findViewById(R.id.calendar_view);
        rvMeals = view.findViewById(R.id.rv_meals);

        adapter = new MealPlanAdapter(this);
        rvMeals.setLayoutManager(new LinearLayoutManager(getContext()));
        rvMeals.setAdapter(adapter);
    }

    // Setup calendar view to select a meal plan date
    private void setupCalendar() {
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            selectedDate = String.format(Locale.getDefault(), "%d-%02d-%02d", year, month + 1, dayOfMonth);
            loadMealsForDate(selectedDate);
        });
    }

    // Load meals for the selected date from Firestore
    private void loadMealsForDate(String date) {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("meal_plans")
                .document(userId)
                .collection(date)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    Map<String, List<MealPlan>> mealsByType = new TreeMap<>();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        MealPlan mealPlan = document.toObject(MealPlan.class);
                        mealPlan.setId(document.getId());

                        mealsByType.computeIfAbsent(mealPlan.getMealType(), k -> new ArrayList<>())
                                .add(mealPlan);
                    }

                    currentMeals = mealsByType;
                    adapter.updateMeals(mealsByType);
                });
    }

    // Handle meal change action
    @Override
    public void onChangeMeal(String mealType) {
        showRecipeSelectionDialog(mealType);
    }

    // Handle meal removal action
    @Override
    public void onRemoveMeal(String mealType, String mealPlanId) {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("meal_plans")
                .document(userId)
                .collection(selectedDate)
                .document(mealPlanId)
                .delete()
                .addOnSuccessListener(aVoid -> loadMealsForDate(selectedDate));
    }

    // Display a dialog to select a recipe for the meal plan
    private void showRecipeSelectionDialog(String mealType) {
        db.collection("recipes")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Recipe> recipes = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Recipe recipe = document.toObject(Recipe.class);
                        recipe.setId(document.getId());
                        recipes.add(recipe);
                    }

                    String[] recipeNames = recipes.stream()
                            .map(Recipe::getName)
                            .toArray(String[]::new);

                    new AlertDialog.Builder(requireContext())
                            .setTitle("Select Recipe")
                            .setItems(recipeNames, (dialog, which) -> {
                                Recipe selectedRecipe = recipes.get(which);
                                saveMealPlan(selectedRecipe, mealType);
                            })
                            .show();
                });
    }

    // Save the selected recipe to the meal plan
    private void saveMealPlan(Recipe recipe, String mealType) {
        String userId = mAuth.getCurrentUser().getUid();

        if (currentMeals != null && currentMeals.containsKey(mealType)) {
            List<MealPlan> existingMeals = currentMeals.get(mealType);
            if (!existingMeals.isEmpty()) {
                String existingMealId = existingMeals.get(0).getId();
                db.collection("meal_plans")
                        .document(userId)
                        .collection(selectedDate)
                        .document(existingMealId)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            addNewMealPlan(userId, recipe, mealType);
                        });
                return;
            }
        }

        addNewMealPlan(userId, recipe, mealType);
    }

    // Add a new meal plan to Firestore
    private void addNewMealPlan(String userId, Recipe recipe, String mealType) {
        MealPlan mealPlan = new MealPlan(recipe.getId(), recipe.getName(), mealType, selectedDate);

        db.collection("meal_plans")
                .document(userId)
                .collection(selectedDate)
                .add(mealPlan)
                .addOnSuccessListener(documentReference -> {
                    loadMealsForDate(selectedDate);
                });
    }

    // Add ingredients from the recipe to the shopping cart
    private void addIngredientsToCart(Recipe recipe) {
        String userId = mAuth.getCurrentUser().getUid();
        List<Map<String, Object>> ingredients = recipe.getIngredients();

        for (Map<String, Object> ingredient : ingredients) {
            String name = (String) ingredient.get("name");
            String quantity = (String) ingredient.get("quantity");
            String unit = (String) ingredient.get("unit");

            CartItem cartItem = new CartItem(name, quantity, unit);
            cartItem.setUserId(userId);

            db.collection("shopping_cart")
                    .add(cartItem)
                    .addOnFailureListener(e -> {
                        Toast.makeText(getContext(),
                                "Error adding ingredient to cart: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    });
        }
    }
}
