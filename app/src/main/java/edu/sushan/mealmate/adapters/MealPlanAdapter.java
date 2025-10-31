package edu.sushan.mealmate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import edu.sushan.mealmate.R;
import edu.sushan.mealmate.models.MealPlan;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.firebase.firestore.FirebaseFirestore;

// Adapter for displaying and managing a meal plan organized by meal type
public class MealPlanAdapter extends RecyclerView.Adapter<MealPlanAdapter.MealPlanViewHolder> {
    private Map<String, List<MealPlan>> mealsByType;
    private final String[] mealTypes = {"BREAKFAST", "LUNCH", "DINNER"}; // Predefined meal types
    private OnMealPlanActionListener listener;
    private boolean readOnly = false;

    // Interface for meal plan action callbacks
    public interface OnMealPlanActionListener {
        void onChangeMeal(String mealType);
        void onRemoveMeal(String mealType, String mealPlanId);
    }

    // Constructor initializing the adapter with an action listener
    public MealPlanAdapter(OnMealPlanActionListener listener) {
        this.mealsByType = new TreeMap<>();
        this.listener = listener;
    }

    // Sets the read-only state and updates the view
    public void setReadOnly(boolean readOnly) {
        this.readOnly = readOnly;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MealPlanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_meal_plan, parent, false);
        return new MealPlanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealPlanViewHolder holder, int position) {
        String mealType = mealTypes[position];
        holder.mealTypeText.setText(mealType);

        List<MealPlan> meals = mealsByType.get(mealType);
        if (meals != null && !meals.isEmpty()) {
            MealPlan meal = meals.get(0);
            holder.recipeName.setText(meal.getRecipeName());
            holder.btnRemoveMeal.setVisibility(readOnly ? View.GONE : View.VISIBLE);

            // Fetch recipe image from Firestore and load it using Glide
            FirebaseFirestore.getInstance()
                    .collection("recipes")
                    .document(meal.getRecipeId())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String imageUrl = documentSnapshot.getString("image");
                            if (imageUrl != null) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageUrl)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.placeholder_recipe)
                                                .error(R.drawable.error_recipe))
                                        .into(holder.recipeImage);
                            }
                        }
                    });

            holder.btnRemoveMeal.setOnClickListener(v ->
                    listener.onRemoveMeal(mealType, meal.getId()));
        } else {
            holder.recipeName.setText("No meal planned");
            holder.btnRemoveMeal.setVisibility(View.GONE);
            holder.recipeImage.setImageResource(R.drawable.placeholder_recipe);
        }

        holder.btnChangeMeal.setVisibility(readOnly ? View.GONE : View.VISIBLE);

        holder.btnChangeMeal.setOnClickListener(v ->
                listener.onChangeMeal(mealType));
    }

    @Override
    public int getItemCount() {
        return mealTypes.length;
    }

    // Updates the meal plan data and refreshes the view
    public void updateMeals(Map<String, List<MealPlan>> newMeals) {
        this.mealsByType = newMeals;
        notifyDataSetChanged();
    }

    // ViewHolder for meal plan items
    static class MealPlanViewHolder extends RecyclerView.ViewHolder {
        TextView mealTypeText;
        TextView recipeName;
        ImageView recipeImage;
        ImageButton btnChangeMeal;
        ImageButton btnRemoveMeal;

        MealPlanViewHolder(View itemView) {
            super(itemView);
            mealTypeText = itemView.findViewById(R.id.text_meal_type);
            recipeName = itemView.findViewById(R.id.text_recipe_name);
            recipeImage = itemView.findViewById(R.id.recipe_image);
            btnChangeMeal = itemView.findViewById(R.id.btn_change_meal);
            btnRemoveMeal = itemView.findViewById(R.id.btn_remove_meal);
        }
    }
}
