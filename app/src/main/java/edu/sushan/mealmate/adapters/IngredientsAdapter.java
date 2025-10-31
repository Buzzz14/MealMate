package edu.sushan.mealmate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Map;
import edu.sushan.mealmate.R;

// Adapter for displaying a list of ingredients in a RecyclerView
public class IngredientsAdapter extends RecyclerView.Adapter<IngredientsAdapter.IngredientViewHolder> {
    private List<Map<String, Object>> ingredients;

    // Constructor to initialize the ingredient list
    public IngredientsAdapter(List<Map<String, Object>> ingredients) {
        this.ingredients = ingredients;
    }

    @NonNull
    @Override
    public IngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for each ingredient item
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ingredient, parent, false);
        return new IngredientViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IngredientViewHolder holder, int position) {
        // Get the ingredient data for the current position
        Map<String, Object> ingredient = ingredients.get(position);
        String quantity = (String) ingredient.get("quantity");
        String unit = (String) ingredient.get("unit");
        String name = (String) ingredient.get("name");

        // Display quantity and unit if both are available
        if (quantity != null && unit != null) {
            holder.quantityText.setVisibility(View.VISIBLE);
            holder.quantityText.setText(String.format("%s %s", quantity, unit));
        } else {
            holder.quantityText.setVisibility(View.GONE);
        }

        // Display the ingredient name
        holder.nameText.setText(name != null ? name : "");
    }

    @Override
    public int getItemCount() {
        return ingredients != null ? ingredients.size() : 0;
    }

    // ViewHolder class for ingredient items
    static class IngredientViewHolder extends RecyclerView.ViewHolder {
        TextView quantityText, nameText;

        IngredientViewHolder(@NonNull View itemView) {
            super(itemView);
            quantityText = itemView.findViewById(R.id.tv_ingredient_quantity);
            nameText = itemView.findViewById(R.id.tv_ingredient_name);
        }
    }
}
