package edu.sushan.mealmate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import edu.sushan.mealmate.R;
import edu.sushan.mealmate.adapters.BaseListAdapter;

// Adapter for displaying a list of instructions in a RecyclerView
public class InstructionsAdapter extends BaseListAdapter<String> {
    private List<String> instructions;

    // Constructor to initialize the instruction list and action listener
    public InstructionsAdapter(List<String> instructions, BaseListAdapter.OnItemActionListener<String> listener) {
        super(listener);
        this.instructions = instructions;
    }

    // Get the instruction at a specific position
    @Override
    protected String getItem(int position) {
        return instructions.get(position);
    }

    // Format the instruction with its position as a numbered step
    @Override
    protected String getItemText(String instruction) {
        int position = instructions.indexOf(instruction);
        return String.format("%d. %s", position + 1, instruction);
    }

    // Return the total number of instructions
    @Override
    public int getItemCount() {
        return instructions.size();
    }
}
