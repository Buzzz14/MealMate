package edu.sushan.mealmate.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import edu.sushan.mealmate.R;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvEmail, recipesCount, mealsPlanned;
    private MaterialButton btnLogout;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the profile fragment layout
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initializeViews(view);  // Bind UI elements
        setupFirebase();        // Initialize Firebase instances
        loadUserData();         // Fetch and display user data
        setupClickListeners();  // Set button click listeners
    }

    // Bind UI elements to variables
    private void initializeViews(View view) {
        tvName = view.findViewById(R.id.tv_name);
        tvEmail = view.findViewById(R.id.tv_email);
        recipesCount = view.findViewById(R.id.recipes_count);
        mealsPlanned = view.findViewById(R.id.meals_planned);
        btnLogout = view.findViewById(R.id.btn_logout);
    }

    // Initialize Firebase authentication and Firestore
    private void setupFirebase() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    // Fetch and display user data from Firebase
    private void loadUserData() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            tvEmail.setText(currentUser.getEmail());
            tvName.setText(currentUser.getDisplayName());

            // Fetch and display user's recipe count
            db.collection("recipes")
                    .whereEqualTo("userId", currentUser.getUid())
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots ->
                            recipesCount.setText(String.valueOf(queryDocumentSnapshots.size())));

            // Fetch and display the count of user's meal plans
            db.collection("meal_plans")
                    .document(currentUser.getUid())
                    .collection("plans")
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots ->
                            mealsPlanned.setText(String.valueOf(queryDocumentSnapshots.size())));
        }
    }

    // Set click listeners for buttons
    private void setupClickListeners() {

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut(); // Log out the user
            navigateToLogin(); // Redirect to login screen
        });
    }

    // Redirect to login screen after logout
    private void navigateToLogin() {
        try {
            Intent intent = new Intent(getActivity(), Class.forName("edu.sushan.mealmate.ui.MainActivity"));
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish(); // Close current activity
            }
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
