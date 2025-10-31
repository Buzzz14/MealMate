package edu.sushan.mealmate.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.ui.DashboardActivity;
import edu.sushan.mealmate.utils.ProgressDialog;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilEmail, tilPassword;  // Input layout for email and password fields
    private TextInputEditText etEmail, etPassword;  // EditText fields for email and password input
    private MaterialButton btnLogin;  // Button to trigger login
    private ProgressDialog progressDialog;  // Custom progress dialog to show during login process
    private FirebaseAuth mAuth;  // Firebase authentication instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);  // Set the layout for the login activity

        initFirebase();  // Initialize Firebase for authentication
        initViews();  // Initialize the views (inputs, buttons)
        setupClickListeners();  // Set up listeners for the back button, forgot password, and login button
    }

    private void initFirebase() {
        mAuth = FirebaseAuth.getInstance();  // Get the Firebase authentication instance
    }

    private void initViews() {
        // Bind the views with their corresponding IDs
        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        progressDialog = new ProgressDialog(this);  // Initialize the progress dialog for showing login progress
    }

    private void setupClickListeners() {
        // Back button to close the activity
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Redirect to forgot password activity
        findViewById(R.id.tv_forgot_password).setOnClickListener(v -> {
            startActivity(new Intent(this, ForgotPasswordActivity.class));
        });

        // Login button click listener
        btnLogin.setOnClickListener(v -> {
            if (validateInputs()) {  // Validate inputs before attempting to log in
                loginUser();  // If inputs are valid, proceed with login
            }
        });
    }

    private boolean validateInputs() {
        boolean isValid = true;

        String email = etEmail.getText().toString().trim();  // Get the email from input
        String password = etPassword.getText().toString().trim();  // Get the password from input

        tilEmail.setError(null);  // Reset any previous error messages
        tilPassword.setError(null);  // Reset any previous error messages

        // Check if email is empty and display error
        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Email is required");
            isValid = false;
        }
        // Validate email format
        else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email address");
            isValid = false;
        }

        // Check if password is empty and display error
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Password is required");
            isValid = false;
        }

        return isValid;  // Return validation result (true if inputs are valid, false otherwise)
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();  // Get the email from input field
        String password = etPassword.getText().toString().trim();  // Get the password from input field

        progressDialog.show("Signing in...");  // Show progress dialog while signing in

        // Firebase login with email and password
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();  // Get the currently logged-in user
                        updateUI(user);  // Update UI with the user details if login is successful
                    } else {
                        progressDialog.dismiss();  // Dismiss progress dialog if login fails
                        Toast.makeText(LoginActivity.this,
                                "Authentication failed: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();  // Show error message for failed login
                        updateUI(null);  // Update UI with null user to reflect failed login
                    }
                });
    }

    private void updateUI(FirebaseUser user) {
        progressDialog.dismiss();  // Dismiss progress dialog after login attempt completes
        if (user != null) {
            // If the user is logged in, navigate to the DashboardActivity
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);  // Clear the current activity stack
            startActivity(intent);  // Start DashboardActivity
            finish();  // Close the login activity
        }
    }
}
