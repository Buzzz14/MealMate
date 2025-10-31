package edu.sushan.mealmate.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.adapters.MealPlanAdapter;
import edu.sushan.mealmate.models.MealPlan;

public class HomeFragment extends Fragment implements MealPlanAdapter.OnMealPlanActionListener {

    private TextView tvWelcome;
    private TextView tvTodayMeals;
    private RecyclerView rvTodayMeals;
    private MealPlanAdapter adapter;
    private Map<String, List<MealPlan>> todayMeals;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String todayDate;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        initializeViews(view);
        setupRecyclerView();
        loadUserInfo();
        loadTodayMeals();

        return view;
    }

    // Initialize UI components and Firebase instances
    private void initializeViews(View view) {
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        tvWelcome = view.findViewById(R.id.tv_welcome);
        tvTodayMeals = view.findViewById(R.id.tv_today_meals);
        rvTodayMeals = view.findViewById(R.id.rv_recent_recipes);
        todayMeals = new TreeMap<>();
        todayDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    // Setup RecyclerView with a linear layout and an adapter
    private void setupRecyclerView() {
        rvTodayMeals.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MealPlanAdapter(this);
        adapter.setReadOnly(true);
        rvTodayMeals.setAdapter(adapter);
    }

    // Load user info and set a welcome message
    private void loadUserInfo() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            tvWelcome.setText("Welcome!");
        }
    }

    // Fetch today's meals from Firestore and update the UI
    private void loadTodayMeals() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        String userId = currentUser.getUid();
        db.collection("meal_plans")
                .document(userId)
                .collection(todayDate)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    Map<String, List<MealPlan>> mealsByType = new TreeMap<>();

                    // Loop through Firestore documents and group meals by type
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        MealPlan mealPlan = document.toObject(MealPlan.class);
                        mealPlan.setId(document.getId());

                        mealsByType.computeIfAbsent(mealPlan.getMealType(), k -> new ArrayList<>())
                                .add(mealPlan);
                    }

                    todayMeals = mealsByType;
                    adapter.updateMeals(mealsByType);
                });
    }

    // Handle meal change action
    @Override
    public void onChangeMeal(String mealType) {
        if (getView() != null) {
            Navigation.findNavController(getView())
                    .navigate(R.id.navigation_meal_planner);
        }
    }

    // Handle meal removal action
    @Override
    public void onRemoveMeal(String mealType, String mealPlanId) {
        if (getView() != null) {
            Navigation.findNavController(getView())
                    .navigate(R.id.navigation_meal_planner);
        }
    }
}
