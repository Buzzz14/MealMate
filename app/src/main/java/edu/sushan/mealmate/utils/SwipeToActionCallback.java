package edu.sushan.mealmate.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.adapters.CartAdapter;
import edu.sushan.mealmate.models.CartItem;

public class SwipeToActionCallback extends ItemTouchHelper.SimpleCallback {
    private final CartAdapter adapter;
    private final ColorDrawable deleteBackground;
    private final ColorDrawable editBackground;
    private final int deleteColor;
    private final int editColor;
    private final Drawable deleteIcon;
    private final Drawable editIcon;

    public SwipeToActionCallback(CartAdapter adapter, Context context) {
        // Enables left and right swipe gestures
        super(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT);
        this.adapter = adapter;

        // Define colors for swipe actions
        deleteColor = Color.parseColor("#FF0000"); // Red for delete
        editColor = Color.parseColor("#008000"); // Green for edit

        // Initialize background drawables for swipe actions
        deleteBackground = new ColorDrawable();
        editBackground = new ColorDrawable();

        // Load icons for delete and edit actions
        deleteIcon = ContextCompat.getDrawable(context, android.R.drawable.ic_menu_delete);
        editIcon = ContextCompat.getDrawable(context, android.R.drawable.ic_menu_edit);
    }

    @Override
    public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder,
                          @NonNull RecyclerView.ViewHolder target) {
        // Drag & drop not supported, so return false
        return false;
    }

    @Override
    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
        int position = viewHolder.getAdapterPosition();

        // Ensure the swiped item is a CartItem before proceeding
        if (adapter.getItem(position) instanceof CartItem) {
            if (direction == ItemTouchHelper.LEFT) {
                adapter.deleteItem(position); // Handle delete action
            } else {
                adapter.editItem(position); // Handle edit action
            }
            adapter.notifyItemChanged(position); // Refresh the item view after the action
        }
    }

    @Override
    public void clearView(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
        super.clearView(recyclerView, viewHolder);
        // Reset item position after swipe animation ends
        viewHolder.itemView.setTranslationX(0);
    }

    @Override
    public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView,
                            @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY,
                            int actionState, boolean isCurrentlyActive) {

        View itemView = viewHolder.itemView;

        // Ignore swipe if item position is invalid or not a CartItem
        if (viewHolder.getAdapterPosition() == -1 ||
                !(adapter.getItem(viewHolder.getAdapterPosition()) instanceof CartItem)) {
            return;
        }

        // Draw appropriate background based on swipe direction
        drawSwipeBackground(c, itemView, dX);

        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
    }

    private void drawSwipeBackground(Canvas c, View itemView, float dX) {
        int iconMargin = (itemView.getHeight() - deleteIcon.getIntrinsicHeight()) / 2;
        int iconTop = itemView.getTop() + iconMargin;
        int iconBottom = iconTop + deleteIcon.getIntrinsicHeight();

        if (dX > 0) {
            drawEditBackground(c, itemView, iconMargin, iconTop, iconBottom, dX);
        } else if (dX < 0) {
            drawDeleteBackground(c, itemView, iconMargin, iconTop, iconBottom, dX);
        }
    }

    private void drawEditBackground(Canvas c, View itemView, int iconMargin,
                                    int iconTop, int iconBottom, float dX) {
        int iconLeft = itemView.getLeft() + iconMargin;
        int iconRight = iconLeft + editIcon.getIntrinsicWidth();

        // Set background color and draw for edit action
        editBackground.setColor(editColor);
        editBackground.setBounds(itemView.getLeft(), itemView.getTop(),
                (int) dX, itemView.getBottom());
        editBackground.draw(c);

        // Draw edit icon
        editIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
        editIcon.draw(c);
    }

    private void drawDeleteBackground(Canvas c, View itemView, int iconMargin,
                                      int iconTop, int iconBottom, float dX) {
        int iconLeft = itemView.getRight() - iconMargin - deleteIcon.getIntrinsicWidth();
        int iconRight = itemView.getRight() - iconMargin;

        // Set background color and draw for delete action
        deleteBackground.setColor(deleteColor);
        deleteBackground.setBounds(itemView.getRight() + (int) dX, itemView.getTop(),
                itemView.getRight(), itemView.getBottom());
        deleteBackground.draw(c);

        // Draw delete icon
        deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
        deleteIcon.draw(c);
    }

    @Override
    public float getSwipeThreshold(@NonNull RecyclerView.ViewHolder viewHolder) {
        return 0.3f; // Defines how far the user must swipe before triggering an action
    }
}
