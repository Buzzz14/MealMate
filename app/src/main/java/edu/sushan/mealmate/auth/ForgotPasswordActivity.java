package edu.sushan.mealmate.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.utils.ProgressDialog;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilEmail;  // Input layout for email field
    private TextInputEditText etEmail;  // EditText for entering email
    private MaterialButton btnResetPassword;  // Button to trigger password reset
    private ProgressDialog progressDialog;  // Custom progress dialog to show reset process
    private FirebaseAuth mAuth;  // Firebase authentication instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);  // Set the layout for the activity

        initFirebase();  // Initialize Firebase authentication
        initViews();  // Initialize views from the layout
        setupClickListeners();  // Set up click listeners for buttons
    }

    private void initFirebase() {
        mAuth = FirebaseAuth.getInstance();  // Get Firebase authentication instance
    }

    private void initViews() {
        // Bind views with their corresponding IDs
        tilEmail = findViewById(R.id.til_email);
        etEmail = findViewById(R.id.et_email);
        btnResetPassword = findViewById(R.id.btn_reset_password);
        progressDialog = new ProgressDialog(this);  // Initialize the progress dialog
    }

    private void setupClickListeners() {
        // Back button to close the activity
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Reset password button click listener
        btnResetPassword.setOnClickListener(v -> {
            if (validateInput()) {  // Check if the input is valid
                resetPassword();  // Call resetPassword if valid
            }
        });
    }

    private boolean validateInput() {
        boolean isValid = true;  // Assume input is valid initially

        String email = etEmail.getText().toString().trim();  // Get the email from input field

        tilEmail.setError(null);  // Reset any previous error message

        // Check if email is empty
        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Email is required");  // Show error if email is empty
            isValid = false;
        }
        // Check if email is in a valid format
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email address");  // Show error if email is invalid
            isValid = false;
        }

        return isValid;  // Return the validation result
    }

    private void resetPassword() {
        String email = etEmail.getText().toString().trim();  // Get the email from input field

        progressDialog.show("Sending reset instructions...");  // Show progress dialog

        // Send password reset email via Firebase Auth
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    progressDialog.dismiss();  // Dismiss the progress dialog after operation completes
                    if (task.isSuccessful()) {
                        // Show success message if email is sent successfully
                        Toast.makeText(ForgotPasswordActivity.this,
                                "Password reset instructions sent to your email",
                                Toast.LENGTH_LONG).show();
                        finish();  // Close the activity after successful reset
                    } else {
                        // Show error message if the operation fails
                        Toast.makeText(ForgotPasswordActivity.this,
                                "Failed to send reset email: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
