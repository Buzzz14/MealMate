package edu.sushan.mealmate.ui.fragments;

import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageButton;
import android.widget.SearchView;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.adapters.RecipeAdapter;
import edu.sushan.mealmate.models.Recipe;

public class RecipesFragment extends Fragment implements RecipeAdapter.OnRecipeClickListener {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private List<Recipe> recipes;
    private SearchView searchView;
    private Spinner sortSpinner;
    private FirebaseFirestore db;
    private SwipeRefreshLayout swipeRefreshLayout;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the fragment layout
        View view = inflater.inflate(R.layout.fragment_recipes, container, false);

        // Initialize UI components
        initializeViews(view);

        // Setup RecyclerView, search, and sorting functionality
        setupRecyclerView();
        setupSearch();
        setupSortSpinner();
        setupSwipeRefresh();

        // Load recipes initially with no filter
        loadRecipes("");

        return view;
    }

    private void initializeViews(View view) {
        // Initialize Firestore database instance
        db = FirebaseFirestore.getInstance();

        // Link UI components with their respective IDs
        recyclerView = view.findViewById(R.id.recycler_recipes);
        searchView = view.findViewById(R.id.search_recipes);
        sortSpinner = view.findViewById(R.id.sort_spinner);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_recipes);

        // Initialize the recipe list
        recipes = new ArrayList<>();
    }

    private void setupRecyclerView() {
        // Configure RecyclerView with a linear layout and adapter
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RecipeAdapter(recipes, this, false);
        recyclerView.setAdapter(adapter);
    }

    private void setupSearch() {
        // Set up search functionality to filter recipes
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                loadRecipes(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadRecipes(newText);
                return true;
            }
        });
    }

    private void setupSortSpinner() {
        // Handle sorting selection changes
        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedSort = parent.getItemAtPosition(position).toString();
                applySorting(selectedSort);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(() -> {
            // Reload recipes with current search query
            String query = searchView.getQuery().toString();
            loadRecipes(query);
        });
    }

    private void loadRecipes(String searchQuery) {
        // Show refresh indicator
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(true);
        }

        // Query recipes collection from Firestore
        Query query = db.collection("recipes");

        // Apply search filter if a query is provided
        if (!searchQuery.isEmpty()) {
            query = query.whereArrayContains("searchKeywords", searchQuery.toLowerCase());
        }

        executeQuery(query);
    }

    private void applySorting(String sortBy) {
        // Base query for retrieving recipes
        Query query = db.collection("recipes");

        // Apply sorting based on user selection
        switch (sortBy) {
            case "Name":
                query = query.orderBy("name", Query.Direction.ASCENDING);
                break;
            case "Prep Time":
                query = query.orderBy("preparationTime", Query.Direction.ASCENDING);
                break;
            case "Cook Time":
                query = query.orderBy("cookTime", Query.Direction.ASCENDING);
                break;
            case "Ingredients":
                query = query.orderBy("ingredients", Query.Direction.ASCENDING);
                break;
        }

        executeQuery(query);
    }

    private void executeQuery(Query query) {
        // Execute the Firestore query and update UI
        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && isAdded()) {
                recipes.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Recipe recipe = document.toObject(Recipe.class);
                    recipe.setId(document.getId());
                    recipes.add(recipe);
                }
                adapter.notifyDataSetChanged();
            }
            // Hide refresh indicator
            if (swipeRefreshLayout != null) {
                swipeRefreshLayout.setRefreshing(false);
            }
        });
    }

    @Override
    public void onRecipeClick(Recipe recipe) {
        // Navigate to the recipe detail screen when a recipe is clicked
        Bundle args = new Bundle();
        args.putString("recipeId", recipe.getId());
        Navigation.findNavController(requireView())
                .navigate(R.id.action_navigation_recipes_to_recipeDetail, args);
    }

    @Override
    public void onEditClick(Recipe recipe) {
        // Placeholder for edit functionality
    }

    @Override
    public void onDeleteClick(Recipe recipe) {
        // Placeholder for delete functionality
    }
}
