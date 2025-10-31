package edu.sushan.mealmate.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.adapters.IngredientsAdapter;
import edu.sushan.mealmate.adapters.InstructionsViewAdapter;
import edu.sushan.mealmate.models.Recipe;

import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.GestureDetector;
import android.util.Log;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import android.graphics.drawable.Drawable;

public class RecipeDetailFragment extends Fragment {
    private String recipeId;
    private ImageView recipeImage;
    private TextView recipeName, prepTime, cookTime;
    private RecyclerView ingredientsRecyclerView, instructionsRecyclerView;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    // Add these class variables
    private ScaleGestureDetector scaleGestureDetector;
    private GestureDetector gestureDetector;
    private float scaleFactor = 1.0f;
    private ImageView recipeImageView;

    // Variables for image panning
    private float lastTouchX;
    private float lastTouchY;
    private float posX = 0;
    private float posY = 0;
    private boolean isDragging = false;

    // Creates a new instance of the fragment with a recipe ID argument
    public static RecipeDetailFragment newInstance(String recipeId) {
        RecipeDetailFragment fragment = new RecipeDetailFragment();
        Bundle args = new Bundle();
        args.putString("recipe_id", recipeId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            recipeId = getArguments().getString("recipeId"); // Retrieve the recipe ID from arguments
        }
        db = FirebaseFirestore.getInstance(); // Initialize Firestore instance
        auth = FirebaseAuth.getInstance();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recipe_detail, container, false);
        
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        
        if (getArguments() != null) {
            recipeId = getArguments().getString("recipeId");
        }
        
        initializeViews(view);
        
        loadRecipeDetails();
        
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize your views
        recipeImageView = view.findViewById(R.id.iv_recipe_image);
    }

    // Initialize views and set up RecyclerViews
    private void initializeViews(View view) {
        recipeImage = view.findViewById(R.id.recipe_image);
        recipeName = view.findViewById(R.id.recipe_name);
        prepTime = view.findViewById(R.id.preparation_time);
        cookTime = view.findViewById(R.id.cook_time);
        ingredientsRecyclerView = view.findViewById(R.id.rv_ingredients);
        instructionsRecyclerView = view.findViewById(R.id.rv_instructions);

        ingredientsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        instructionsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    // Load recipe details from Firestore database
    private void loadRecipeDetails() {
        if (recipeId == null || !isAdded()) {
            return;
        }
        
        db.collection("recipes").document(recipeId).get()
            .addOnSuccessListener(documentSnapshot -> {
                if (isAdded()) {  // Check if fragment is still attached
                    Recipe recipe = documentSnapshot.toObject(Recipe.class);
                    if (recipe != null) {
                        recipe.setId(documentSnapshot.getId());
                        displayRecipeDetails(recipe);
                    }
                }
            })
            .addOnFailureListener(e -> {
                if (isAdded() && getContext() != null) {  // Check if fragment is still attached
                    Toast.makeText(getContext(), "Error loading recipe: " + e.getMessage(), 
                                 Toast.LENGTH_SHORT).show();
                }
            });
    }

    // Display recipe details in the UI
    private void displayRecipeDetails(Recipe recipe) {
        if (!isAdded() || getView() == null) {
            return;
        }

        recipeName.setText(recipe.getName());
        prepTime.setText(String.format("Prep: %s min", recipe.getPreparationTime()));
        cookTime.setText(String.format("Cook: %s min", recipe.getCookTime()));

        if (recipe.getImage() != null && !recipe.getImage().isEmpty() && recipeImage != null) {
            if (getContext() != null) {
                Glide.with(requireContext())
                    .load(recipe.getImage())
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, 
                                                   Target<Drawable> target, boolean isFirstResource) {
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, 
                                                      Target<Drawable> target, DataSource dataSource, 
                                                      boolean isFirstResource) {
                            if (isAdded() && recipeImage != null) {
                                setupPinchToZoom();
                            }
                            return false;
                        }
                    })
                    .into(recipeImage);
            }
        }

        // Set up adapters for ingredients and instructions lists
        ingredientsRecyclerView.setAdapter(new IngredientsAdapter(recipe.getIngredients()));
        instructionsRecyclerView.setAdapter(new InstructionsViewAdapter(recipe.getInstructions()));
    }

    /**
     * Set up pinch-to-zoom gesture detection for the recipe image
     */
    private void setupPinchToZoom() {
        if (recipeImage == null) {
            return;
        }
        
        // Initialize the scale gesture detector
        scaleGestureDetector = new ScaleGestureDetector(requireContext(), new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                scaleFactor *= detector.getScaleFactor();
                scaleFactor = Math.max(0.5f, Math.min(scaleFactor, 3.0f));
                recipeImage.setScaleX(scaleFactor);
                recipeImage.setScaleY(scaleFactor);
                return true;
            }
        });
        
        // Initialize the gesture detector for double-tap
        gestureDetector = new GestureDetector(requireContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                resetZoomAndPosition();
                return true;
            }
        });
        
        // Set touch listener on the image view
        recipeImage.setOnTouchListener((v, event) -> {
            if (gestureDetector.onTouchEvent(event)) {
                return true;
            }
            
            scaleGestureDetector.onTouchEvent(event);
            
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    lastTouchX = event.getX();
                    lastTouchY = event.getY();
                    isDragging = true;
                    break;
                    
                case MotionEvent.ACTION_MOVE:
                    if (isDragging && scaleFactor > 1.0f) {
                        float deltaX = event.getX() - lastTouchX;
                        float deltaY = event.getY() - lastTouchY;
                        
                        posX += deltaX;
                        posY += deltaY;
                        
                        float maxDeltaX = recipeImage.getWidth() * (scaleFactor - 1) / 2;
                        float maxDeltaY = recipeImage.getHeight() * (scaleFactor - 1) / 2;
                        
                        posX = Math.max(-maxDeltaX, Math.min(maxDeltaX, posX));
                        posY = Math.max(-maxDeltaY, Math.min(maxDeltaY, posY));
                        
                        recipeImage.setTranslationX(posX);
                        recipeImage.setTranslationY(posY);
                        
                        lastTouchX = event.getX();
                        lastTouchY = event.getY();
                    }
                    break;
                    
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    isDragging = false;
                    break;
            }
            
            return true;
        });
    }

    // Add this method to reset zoom and position
    private void resetZoomAndPosition() {
        scaleFactor = 1.0f;
        posX = 0;
        posY = 0;
        recipeImage.setScaleX(1.0f);
        recipeImage.setScaleY(1.0f);
        recipeImage.setTranslationX(0);
        recipeImage.setTranslationY(0);
    }
}
