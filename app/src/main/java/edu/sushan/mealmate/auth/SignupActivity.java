package edu.sushan.mealmate.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.utils.ProgressDialog;

public class SignupActivity extends AppCompatActivity {

    // Declare input fields and other UI elements
    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private MaterialButton btnSignup;
    private ProgressDialog progressDialog;
    private FirebaseAuth mAuth;  // Firebase authentication instance

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);  // Set the layout for signup activity

        initFirebase();  // Initialize Firebase authentication instance
        initViews();  // Initialize the views (inputs, buttons)
        setupClickListeners();  // Set up click listeners for back button and signup button
    }

    private void initFirebase() {
        mAuth = FirebaseAuth.getInstance();  // Initialize Firebase authentication instance
    }

    private void initViews() {
        // Bind the views with their corresponding IDs in the layout
        tilName = findViewById(R.id.til_name);
        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);

        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);

        btnSignup = findViewById(R.id.btn_signup);  // Signup button

        progressDialog = new ProgressDialog(this);  // Initialize the custom progress dialog
    }

    private void setupClickListeners() {
        // Back button click listener to finish activity
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Signup button click listener to validate inputs and create an account
        btnSignup.setOnClickListener(v -> {
            if (validateInputs()) {  // Validate inputs before proceeding
                createAccount();  // Create account if inputs are valid
            }
        });
    }

    // Validate user input fields
    private boolean validateInputs() {
        boolean isValid = true;

        String name = etName.getText().toString().trim();  // Get name input
        String email = etEmail.getText().toString().trim();  // Get email input
        String password = etPassword.getText().toString().trim();  // Get password input
        String confirmPassword = etConfirmPassword.getText().toString().trim();  // Get confirm password input

        // Clear previous error messages
        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);

        // Check if name is empty
        if (TextUtils.isEmpty(name)) {
            tilName.setError("Name is required");
            isValid = false;
        }

        // Check if email is empty or invalid
        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Email is required");
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email address");
            isValid = false;
        }

        // Check if password is empty or less than 6 characters
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            tilPassword.setError("Password must be at least 6 characters");
            isValid = false;
        }

        // Check if confirm password is empty or doesn't match the password
        if (TextUtils.isEmpty(confirmPassword)) {
            tilConfirmPassword.setError("Please confirm your password");
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError(getString(R.string.passwords_dont_match));
            isValid = false;
        }

        return isValid;  // Return whether all inputs are valid
    }

    // Create a new account with the provided email and password
    private void createAccount() {
        String email = etEmail.getText().toString().trim();  // Get email input
        String password = etPassword.getText().toString().trim();  // Get password input

        progressDialog.show("Creating your account...");  // Show progress dialog while account is being created

        // Firebase authentication to create a user with email and password
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();  // Get the current user
                        updateUI(user);  // Update UI with the user information
                    } else {
                        progressDialog.dismiss();  // Dismiss progress dialog on failure
                        Toast.makeText(SignupActivity.this,
                                "Authentication failed: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();  // Show failure message
                        updateUI(null);  // Update UI with null user for failure case
                    }
                });
    }

    // Update UI based on whether the user is successfully created
    private void updateUI(FirebaseUser user) {
        progressDialog.dismiss();  // Dismiss the progress dialog after completion

        if (user != null) {  // If user is created successfully
            Toast.makeText(this, R.string.account_created, Toast.LENGTH_SHORT).show();  // Show success message

            // Navigate to LoginActivity after successful signup
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);  // Clear the activity stack to prevent going back to signup
            startActivity(intent);  // Start LoginActivity
            finish();  // Close the signup activity
        }
    }
}
