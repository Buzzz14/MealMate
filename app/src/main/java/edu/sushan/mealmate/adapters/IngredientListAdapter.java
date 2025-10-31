package edu.sushan.mealmate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Map;
import edu.sushan.mealmate.R;

// Adapter for displaying a list of ingredients in a RecyclerView
public class IngredientListAdapter extends BaseListAdapter<Map<String, Object>> {
    private List<Map<String, Object>> ingredients;

    // Constructor to initialize ingredient list and action listener
    public IngredientListAdapter(List<Map<String, Object>> ingredients, BaseListAdapter.OnItemActionListener<Map<String, Object>> listener) {
        super(listener);
        this.ingredients = ingredients;
    }

    // Get ingredient at a specific position
    @Override
    protected Map<String, Object> getItem(int position) {
        return ingredients.get(position);
    }

    // Format and return ingredient details as a displayable string
    @Override
    protected String getItemText(Map<String, Object> ingredient) {
        return String.format("%s (%s %s) - %s",
                ingredient.get("name"),
                ingredient.get("quantity"),
                ingredient.get("unit"),
                ingredient.get("category"));
    }

    // Return the total number of ingredients
    @Override
    public int getItemCount() {
        return ingredients.size();
    }
}
