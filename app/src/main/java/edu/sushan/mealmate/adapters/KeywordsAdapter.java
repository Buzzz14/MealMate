package edu.sushan.mealmate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageButton;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import edu.sushan.mealmate.R;

// Adapter for displaying and managing a list of keywords in a RecyclerView
public class KeywordsAdapter extends BaseListAdapter<String> {
    private List<String> keywords;

    // Constructor to initialize the keywords list and action listener
    public KeywordsAdapter(List<String> keywords, BaseListAdapter.OnItemActionListener<String> listener) {
        super(listener);
        this.keywords = keywords;
    }

    // Get the keyword at a specific position
    @Override
    protected String getItem(int position) {
        return keywords.get(position);
    }

    // Return the keyword text for display
    @Override
    protected String getItemText(String keyword) {
        return keyword;
    }

    // Return the total number of keywords
    @Override
    public int getItemCount() {
        return keywords.size();
    }
}
