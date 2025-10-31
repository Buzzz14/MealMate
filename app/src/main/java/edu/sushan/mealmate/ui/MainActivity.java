package edu.sushan.mealmate.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.auth.LoginActivity;
import edu.sushan.mealmate.auth.SignupActivity;
import edu.sushan.mealmate.utils.ProgressDialog;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    // UI components
    private MaterialButton btnSignup;
    private MaterialButton btnLogin;

    // Utility components
    private ProgressDialog progressDialog;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initFirebase();       // Initialize Firebase authentication
        initViews();          // Initialize UI components
        setupClickListeners();// Set click listeners for buttons
        initProgressDialog(); // Initialize progress dialog
    }

    // Initialize Firebase Authentication
    private void initFirebase() {
        mAuth = FirebaseAuth.getInstance();
    }

    @Override
    protected void onStart() {
        super.onStart();

        // Check if a user is already logged in
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // Redirect to Dashboard and clear activity stack
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }

    // Initialize UI elements
    private void initViews() {
        btnSignup = findViewById(R.id.btn_signup);
        btnLogin = findViewById(R.id.btn_login);
    }

    // Set click listeners for buttons
    private void setupClickListeners() {
        btnSignup.setOnClickListener(this);
        btnLogin.setOnClickListener(this);
    }

    // Initialize and configure progress dialog
    private void initProgressDialog() {
        progressDialog = new ProgressDialog(this);
    }

    @Override
    public void onClick(View view) {
        int viewId = view.getId();

        // Handle button clicks
        if (viewId == R.id.btn_signup) {
            handleSignup();
        } else if (viewId == R.id.btn_login) {
            handleLogin();
        }
    }

    // Navigate to Signup screen
    private void handleSignup() {
        Intent intent = new Intent(this, SignupActivity.class);
        startActivity(intent);
    }

    // Navigate to Login screen
    private void handleLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Dismiss progress dialog to prevent memory leaks
        if (progressDialog != null) {
            progressDialog.dismiss();
        }
    }
}
