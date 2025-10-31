package edu.sushan.mealmate.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.models.CartItem;

// Adapter for managing cart items and category headers in a RecyclerView
public class CartAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_HEADER = 0; // Type for category headers
    private static final int TYPE_ITEM = 1;   // Type for cart items

    private List<Object> items;
    private OnCartItemActionListener listener;

    // Interface for handling item-level actions
    public interface OnCartItemActionListener {
        void onItemChecked(CartItem item, boolean isChecked);
        void onDeleteItem(CartItem item);
        void onEditItem(CartItem item);
    }

    // Constructor to initialize adapter with items and listener
    public CartAdapter(List<Object> items, OnCartItemActionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof String ? TYPE_HEADER : TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_category_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_cart, parent, false);
            return new ItemViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind((String) items.get(position));
        } else if (holder instanceof ItemViewHolder) {
            ((ItemViewHolder) holder).bind((CartItem) items.get(position));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // Update the list of items and refresh the view
    public void updateList(List<Object> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    // Delete an item at a specific position
    public void deleteItem(int position) {
        if (items.get(position) instanceof CartItem) {
            CartItem item = (CartItem) items.get(position);
            listener.onDeleteItem(item);
        }
    }

    // Edit an item at a specific position
    public void editItem(int position) {
        if (items.get(position) instanceof CartItem) {
            CartItem item = (CartItem) items.get(position);
            listener.onEditItem(item);
        }
    }

    // Get an item at a specific position
    public Object getItem(int position) {
        return items.get(position);
    }

    // ViewHolder for category headers
    class HeaderViewHolder extends RecyclerView.ViewHolder {
        private TextView tvCategoryHeader;

        HeaderViewHolder(View itemView) {
            super(itemView);
            tvCategoryHeader = itemView.findViewById(R.id.tv_category_header);
        }

        void bind(String category) {
            tvCategoryHeader.setText(category);
        }
    }

    // ViewHolder for cart items
    class ItemViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        TextView itemName;
        TextView quantity;

        ItemViewHolder(View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkbox_purchased);
            itemName = itemView.findViewById(R.id.text_item_name);
            quantity = itemView.findViewById(R.id.text_quantity);
        }

        // Bind cart item data to views
        void bind(CartItem item) {
            itemName.setText(item.getName());
            quantity.setText(String.format("%s %s", item.getQuantity(), item.getUnit()));
            checkBox.setChecked(item.isPurchased());

            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onItemChecked(item, isChecked);
                }
            });
        }
    }
}
