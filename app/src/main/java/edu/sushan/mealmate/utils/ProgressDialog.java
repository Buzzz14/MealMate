package edu.sushan.mealmate.utils;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import edu.sushan.mealmate.R;

public class ProgressDialog {
    private Dialog dialog;

    // Constructor to initialize the custom progress dialog
    public ProgressDialog(Context context) {
        dialog = new Dialog(context);

        // Inflate the custom progress dialog layout
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_progress, null);
        dialog.setContentView(view);

        // Prevent dialog from being dismissed by back press or outside touch
        dialog.setCancelable(false);
    }

    // Show the progress dialog with a custom message
    public void show(String message) {
        TextView messageText = dialog.findViewById(R.id.progress_message);
        messageText.setText(message);
        dialog.show();
    }

    // Dismiss the progress dialog if it is currently displayed
    public void dismiss() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
    }
}
