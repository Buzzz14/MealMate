package edu.sushan.mealmate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import edu.sushan.mealmate.R;

// Adapter for displaying a read-only list of instructions in a RecyclerView
public class InstructionsViewAdapter extends RecyclerView.Adapter<InstructionsViewAdapter.ViewHolder> {
    private List<String> instructions;

    // Constructor to initialize the instructions list
    public InstructionsViewAdapter(List<String> instructions) {
        this.instructions = instructions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the layout for individual instruction item
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_instruction_view, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Get the instruction and set it with a numbered format
        String instruction = instructions.get(position);
        holder.instructionText.setText(String.format("%d. %s", position + 1, instruction));
    }

    @Override
    public int getItemCount() {
        return instructions.size();
    }

    // ViewHolder class for instruction items
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView instructionText;

        ViewHolder(View itemView) {
            super(itemView);
            instructionText = itemView.findViewById(R.id.tv_instruction);
        }
    }
}
