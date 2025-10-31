package edu.sushan.mealmate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import edu.sushan.mealmate.R;

// Generic base adapter class for RecyclerView
public abstract class BaseListAdapter<T> extends RecyclerView.Adapter<BaseListAdapter.ViewHolder> {

    // Interface to handle item actions like edit and remove
    public interface OnItemActionListener<T> {
        void onEdit(T item, int position);
        void onRemove(int position);
    }

    protected OnItemActionListener<T> listener; // Listener for item actions

    // Constructor to set the action listener
    public BaseListAdapter(OnItemActionListener<T> listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item layout
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_base_list, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        T item = getItem(position); // Get the item at the current position
        holder.itemText.setText(getItemText(item)); // Set item text

        // Handle edit button click
        holder.editButton.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (listener != null && adapterPosition != RecyclerView.NO_POSITION) {
                listener.onEdit(getItem(adapterPosition), adapterPosition);
            }
        });

        // Handle remove button click
        holder.removeButton.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (listener != null && adapterPosition != RecyclerView.NO_POSITION) {
                listener.onRemove(adapterPosition);
            }
        });
    }

    // Abstract method to get item at a specific position
    protected abstract T getItem(int position);

    // Abstract method to get item text representation
    protected abstract String getItemText(T item);

    // ViewHolder class to hold and recycle views
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView itemText;
        ImageButton editButton;
        ImageButton removeButton;

        ViewHolder(View view) {
            super(view);
            itemText = view.findViewById(R.id.tv_item_text);
            editButton = view.findViewById(R.id.btn_edit);
            removeButton = view.findViewById(R.id.btn_remove);
        }
    }
}
