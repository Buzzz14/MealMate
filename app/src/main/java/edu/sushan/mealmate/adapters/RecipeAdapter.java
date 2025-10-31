package edu.sushan.mealmate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ImageButton;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.models.Recipe;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.CollectionReference;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<Recipe> recipeList;  // List to hold the recipes
    private OnRecipeClickListener listener;  // Listener for item clicks
    private boolean showEditControls;  // Flag to show/hide edit controls
    private FirebaseFirestore db;  // Firestore instance for database interaction

    // Interface for handling recipe item clicks
    public interface OnRecipeClickListener {
        void onRecipeClick(Recipe recipe);
        void onEditClick(Recipe recipe);
        void onDeleteClick(Recipe recipe);
    }

    // Constructor for RecipeAdapter
    public RecipeAdapter(List<Recipe> recipeList, OnRecipeClickListener listener, boolean showEditControls) {
        this.recipeList = recipeList;
        this.listener = listener;
        this.showEditControls = showEditControls;
        this.db = FirebaseFirestore.getInstance();  // Initialize Firestore
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the recipe item layout
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);  // Get the current recipe

        // Set the recipe name, preparation time, and cook time
        holder.recipeName.setText(recipe.getName());
        holder.preparationTime.setText(String.format("Prep: %s min", recipe.getPreparationTime()));
        holder.cookTime.setText(String.format("Cook: %s min", recipe.getCookTime()));

        // Set the ingredient count
        int ingredientCount = recipe.getIngredients() != null ? recipe.getIngredients().size() : 0;
        holder.ingredientCount.setText(String.format("%d ingredients", ingredientCount));

        // Load the recipe image using Glide
        Glide.with(holder.itemView.getContext())
                .load(recipe.getImage())
                .apply(new RequestOptions()
                        .placeholder(R.drawable.placeholder_recipe)  // Placeholder image
                        .error(R.drawable.error_recipe))  // Error image
                .into(holder.recipeImage);

        // Set up click listener for the recipe item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRecipeClick(recipe);  // Trigger the recipe click listener
            }
        });

        // Set up edit button click listener
        holder.editButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(recipe);  // Trigger the edit button listener
            }
        });

        // Set up delete button click listener
        holder.deleteButton.setOnClickListener(v -> {
            if (listener != null) {
                checkRecipeUsage(recipe, isUsed -> {
                    if (isUsed) {
                        // If the recipe is being used in a meal plan, show a warning dialog
                        new AlertDialog.Builder(v.getContext())
                                .setTitle("Cannot Delete Recipe")
                                .setMessage("This recipe is currently used in a meal plan. Please remove it from all meal plans before deleting.")
                                .setPositiveButton("OK", null)
                                .show();
                    } else {
                        listener.onDeleteClick(recipe);  // Trigger the delete button listener
                    }
                });
            }
        });

        // Show or hide the edit and delete buttons based on the flag
        holder.editButton.setVisibility(showEditControls ? View.VISIBLE : View.GONE);
        holder.deleteButton.setVisibility(showEditControls ? View.VISIBLE : View.GONE);
    }

    @Override
    public int getItemCount() {
        return recipeList.size();  // Return the total number of items in the list
    }

    // Method to update the recipe list and notify the adapter
    public void updateList(List<Recipe> newList) {
        this.recipeList = newList;
        notifyDataSetChanged();  // Notify the adapter that the data has changed
    }

    // Method to check if the recipe is being used in a meal plan
    private void checkRecipeUsage(Recipe recipe, OnRecipeUsageCheckListener callback) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();  // Get current user ID

        // Query Firestore to check if the recipe is used in any meal plans
        db.collection("meal_plans")
                .document(userId)
                .collection("meals")
                .whereEqualTo("recipeId", recipe.getId())  // Match the recipe ID
                .get()
                .addOnSuccessListener(mealPlans -> {
                    // If the recipe is found in meal plans, callback with true
                    if (!mealPlans.isEmpty()) {
                        callback.onCheckComplete(true);
                    } else {
                        callback.onCheckComplete(false);  // No usage found, callback with false
                    }
                })
                .addOnFailureListener(e -> callback.onCheckComplete(false));  // If the query fails, callback with false
    }

    // Interface for checking if a recipe is used in a meal plan
    interface OnRecipeUsageCheckListener {
        void onCheckComplete(boolean isUsed);
    }

    // ViewHolder class to hold the views for each recipe item
    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        TextView recipeName, preparationTime, cookTime, ingredientCount;
        ImageView recipeImage;
        ImageButton editButton, deleteButton;

        // Constructor to bind the views
        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            recipeName = itemView.findViewById(R.id.recipe_name);
            preparationTime = itemView.findViewById(R.id.preparation_time);
            cookTime = itemView.findViewById(R.id.cook_time);
            ingredientCount = itemView.findViewById(R.id.ingredient_count);
            recipeImage = itemView.findViewById(R.id.recipe_image);
            editButton = itemView.findViewById(R.id.btn_edit);
            deleteButton = itemView.findViewById(R.id.btn_delete);
        }
    }
}
