package edu.sushan.mealmate.ui.fragments;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.adapters.RecipeAdapter;
import edu.sushan.mealmate.models.Recipe;
import com.bumptech.glide.Glide;
import edu.sushan.mealmate.utils.ProgressDialog;
import edu.sushan.mealmate.utils.ImgurUploader;
import edu.sushan.mealmate.adapters.IngredientListAdapter;
import edu.sushan.mealmate.adapters.InstructionsAdapter;
import edu.sushan.mealmate.adapters.KeywordsAdapter;
import edu.sushan.mealmate.adapters.BaseListAdapter;

public class MyRecipesFragment extends Fragment implements RecipeAdapter.OnRecipeClickListener {
    // UI components
    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private BottomSheetDialog currentDialog;
    private SwipeRefreshLayout swipeRefreshLayout;
    
    // Data collections
    private List<Recipe> recipes;
    private List<Map<String, Object>> ingredientsList = new ArrayList<>();
    private List<String> instructionsList = new ArrayList<>();
    private List<String> keywordsList = new ArrayList<>();
    
    // Adapters for recipe components
    private IngredientListAdapter ingredientsAdapter;
    private InstructionsAdapter instructionsAdapter;
    private KeywordsAdapter keywordsAdapter;
    
    // Firebase components
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    
    // Image handling
    private static final int PICK_IMAGE_REQUEST = 1;
    private final String[] imageUrl = {null}; // Array to allow modification from inner classes

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_recipes, container, false);
        
        initializeViews(view);
        setupRecyclerView();
        setupSwipeRefresh();
        loadUserRecipes();
        
        return view;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.toolbar_menu, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return super.onOptionsItemSelected(item);
    }

    /**
     * Initialize Firebase and UI components
     */
    private void initializeViews(View view) {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        recyclerView = view.findViewById(R.id.rv_my_recipes);
        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_my_recipes);
        recipes = new ArrayList<>();

        FloatingActionButton fabAddRecipe = view.findViewById(R.id.fab_add_recipe);
        fabAddRecipe.setOnClickListener(v -> showAddRecipeDialog());
    }

    /**
     * Set up the RecyclerView with adapter
     */
    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RecipeAdapter(recipes, this, true);
        recyclerView.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(this::loadUserRecipes);
    }

    /**
     * Load user's recipes from Firestore
     */
    private void loadUserRecipes() {
        // Show refresh indicator
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(true);
        }

        String userId = auth.getCurrentUser().getUid();
        db.collection("recipes")
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener((value, error) -> {
                // Hide refresh indicator
                if (swipeRefreshLayout != null) {
                    swipeRefreshLayout.setRefreshing(false);
                }

                if (error != null || value == null) return;

                recipes.clear();
                for (DocumentSnapshot doc : value) {
                    Recipe recipe = doc.toObject(Recipe.class);
                    if (recipe != null) {
                        recipe.setId(doc.getId());
                        recipes.add(recipe);
                    }
                }
                adapter.notifyDataSetChanged();
            });
    }

    /**
     * Display bottom sheet dialog for adding a new recipe
     */
    private void showAddRecipeDialog() {
        // Create and configure bottom sheet dialog
        currentDialog = new BottomSheetDialog(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_recipe, null);
        currentDialog.setContentView(dialogView);

        // Configure bottom sheet to be full screen
        View bottomSheet = currentDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            behavior.setSkipCollapsed(true);
            
            ViewGroup.LayoutParams layoutParams = bottomSheet.getLayoutParams();
            layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT;
            bottomSheet.setLayoutParams(layoutParams);
        }

        // Set up ingredients recycler view and adapter
        RecyclerView ingredientsRecyclerView = dialogView.findViewById(R.id.rv_ingredients_list);
        View ingredientInput = dialogView.findViewById(R.id.ingredient_input);
        
        ingredientsAdapter = new IngredientListAdapter(ingredientsList, new BaseListAdapter.OnItemActionListener<Map<String, Object>>() {
            @Override
            public void onEdit(Map<String, Object> item, int position) {
                showEditIngredientDialog(item, position);
            }

            @Override
            public void onRemove(int position) {
                ingredientsList.remove(position);
                ingredientsAdapter.notifyItemRemoved(position);
            }
        });
        
        ingredientsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        ingredientsRecyclerView.setAdapter(ingredientsAdapter);

        // Set up instructions recycler view and adapter
        RecyclerView instructionsRecyclerView = dialogView.findViewById(R.id.rv_instructions_list);
        instructionsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        instructionsAdapter = new InstructionsAdapter(instructionsList, new BaseListAdapter.OnItemActionListener<String>() {
            @Override
            public void onEdit(String item, int position) {
                showEditInstructionDialog(item, position);
            }

            @Override
            public void onRemove(int position) {
                instructionsList.remove(position);
                instructionsAdapter.notifyItemRemoved(position);
            }
        });
        instructionsRecyclerView.setAdapter(instructionsAdapter);

        // Set up keywords recycler view and adapter
        RecyclerView keywordsRecyclerView = dialogView.findViewById(R.id.rv_keywords_list);
        keywordsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        keywordsAdapter = new KeywordsAdapter(keywordsList, new BaseListAdapter.OnItemActionListener<String>() {
            @Override
            public void onEdit(String item, int position) {
                showEditKeywordDialog(item, position);
            }

            @Override
            public void onRemove(int position) {
                keywordsList.remove(position);
                keywordsAdapter.notifyItemRemoved(position);
            }
        });
        keywordsRecyclerView.setAdapter(keywordsAdapter);

        // Set up button click listeners
        setupDialogButtonListeners(dialogView, ingredientInput);

        // Enable scrolling
        ScrollView scrollView = (ScrollView) dialogView;
        scrollView.setVerticalScrollBarEnabled(true);
        scrollView.setScrollbarFadingEnabled(false);

        currentDialog.show();
    }

    /**
     * Set up click listeners for all buttons in the add/edit recipe dialog
     */
    private void setupDialogButtonListeners(View dialogView, View ingredientInput) {
        // Add ingredient button
        dialogView.findViewById(R.id.btn_add_ingredient).setOnClickListener(v -> {
            EditText nameInput = ingredientInput.findViewById(R.id.et_ingredient_name);
            Spinner categorySpinner = ingredientInput.findViewById(R.id.spinner_ingredient_category);
            EditText quantityInput = ingredientInput.findViewById(R.id.et_ingredient_quantity);
            EditText unitInput = ingredientInput.findViewById(R.id.et_ingredient_unit);

            String name = nameInput.getText().toString().trim();
            String category = categorySpinner.getSelectedItem().toString();
            String quantity = quantityInput.getText().toString().trim();
            String unit = unitInput.getText().toString().trim();

            if (!name.isEmpty() && !quantity.isEmpty() && !unit.isEmpty()) {
                Map<String, Object> ingredient = new HashMap<>();
                ingredient.put("name", name);
                ingredient.put("category", category);
                ingredient.put("quantity", quantity);
                ingredient.put("unit", unit);
                
                ingredientsList.add(ingredient);
                ingredientsAdapter.notifyItemInserted(ingredientsList.size() - 1);
                
                // Clear input fields
                nameInput.setText("");
                quantityInput.setText("");
                unitInput.setText("");
                categorySpinner.setSelection(0);
            } else {
                Toast.makeText(getContext(), "Please fill all ingredient fields", Toast.LENGTH_SHORT).show();
            }
        });

        // Add image button
        dialogView.findViewById(R.id.btn_add_image).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        });

        // Save recipe button
        dialogView.findViewById(R.id.btn_save_recipe).setOnClickListener(v -> {
            EditText nameInput = dialogView.findViewById(R.id.et_recipe_name);
            EditText prepTimeInput = dialogView.findViewById(R.id.et_prep_time);
            EditText cookTimeInput = dialogView.findViewById(R.id.et_cook_time);

            String name = nameInput.getText().toString().trim();
            String prepTime = prepTimeInput.getText().toString().trim();
            String cookTime = cookTimeInput.getText().toString().trim();

            if (validateInputs(name, prepTime, cookTime, ingredientsList, instructionsList)) {
                saveRecipe(name, prepTime, cookTime, ingredientsList, imageUrl[0], 
                          instructionsList, keywordsList);
            }
        });

        // Add instruction button
        dialogView.findViewById(R.id.btn_add_instruction).setOnClickListener(v -> {
            EditText instructionInput = dialogView.findViewById(R.id.et_instruction);
            String instruction = instructionInput.getText().toString().trim();
            
            if (!instruction.isEmpty()) {
                instructionsList.add(instruction);
                instructionsAdapter.notifyItemInserted(instructionsList.size() - 1);
                instructionInput.setText("");
            }
        });

        // Add keyword button
        dialogView.findViewById(R.id.btn_add_keyword).setOnClickListener(v -> {
            EditText keywordInput = dialogView.findViewById(R.id.et_keyword);
            String keyword = keywordInput.getText().toString().trim().toLowerCase();
            
            if (!keyword.isEmpty() && !keywordsList.contains(keyword)) {
                keywordsList.add(keyword);
                keywordsAdapter.notifyItemInserted(keywordsList.size() - 1);
                keywordInput.setText("");
            }
        });
    }

    /**
     * Validate user inputs before saving recipe
     */
    private boolean validateInputs(String name, String prepTime, String cookTime, 
                                 List<Map<String, Object>> ingredients,
                                 List<String> instructions) {
        if (name.isEmpty() || prepTime.isEmpty() || cookTime.isEmpty()) {
            Toast.makeText(getContext(), "Please fill in all required fields", 
                          Toast.LENGTH_SHORT).show();
            return false;
        }
        if (ingredients.isEmpty()) {
            Toast.makeText(getContext(), "Please add at least one ingredient", 
                          Toast.LENGTH_SHORT).show();
            return false;
        }
        if (instructions.isEmpty()) {
            Toast.makeText(getContext(), "Please add at least one instruction", 
                          Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    /**
     * Save a new recipe to Firestore
     */
    private void saveRecipe(String name, String prepTime, String cookTime, 
                           List<Map<String, Object>> ingredients, String imageUrl,
                           List<String> instructions, List<String> keywords) {
        String userId = auth.getCurrentUser().getUid();
        
        Map<String, Object> recipe = new HashMap<>();
        recipe.put("name", name);
        recipe.put("preparationTime", prepTime);
        recipe.put("cookTime", cookTime);
        recipe.put("ingredients", ingredients);
        recipe.put("instructions", instructions);
        recipe.put("searchKeywords", keywords);
        recipe.put("userId", userId);
        recipe.put("createdAt", new Date());
        if (imageUrl != null) {
            recipe.put("image", imageUrl);
        }

        db.collection("recipes")
            .add(recipe)
            .addOnSuccessListener(documentReference -> {
                Recipe newRecipe = new Recipe();
                newRecipe.setId(documentReference.getId());
                newRecipe.setName(name);
                newRecipe.setPreparationTime(prepTime);
                newRecipe.setCookTime(cookTime);
                newRecipe.setIngredients(new ArrayList<>(ingredients));
                newRecipe.setInstructions(instructions);
                newRecipe.setSearchKeywords(keywords);
                newRecipe.setImage(imageUrl);
                newRecipe.setCreatedAt(new com.google.firebase.Timestamp(new Date()));

                recipes.add(0, newRecipe);
                adapter.notifyItemInserted(0);
                
                Toast.makeText(getContext(), "Recipe added successfully", Toast.LENGTH_SHORT).show();
                currentDialog.dismiss();
            })
            .addOnFailureListener(e -> {
                Toast.makeText(getContext(), "Error adding recipe: " + e.getMessage(), 
                             Toast.LENGTH_SHORT).show();
            });
    }

    /**
     * Handle image selection result
     */
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            uploadImage(imageUri);
        }
    }

    /**
     * Upload selected image to Imgur
     */
    private void uploadImage(Uri imageUri) {
        if (imageUri == null) {
            Toast.makeText(requireContext(), "No image selected", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(requireContext());
        progressDialog.show("Uploading image...");

        ImgurUploader.uploadImage(requireContext(), imageUri, new ImgurUploader.UploadCallback() {
            @Override
            public void onSuccess(String imageUrl) {
                requireActivity().runOnUiThread(() -> {
                    progressDialog.dismiss();
                    if (currentDialog != null && isAdded()) {
                        ImageView recipeImage = currentDialog.findViewById(R.id.iv_recipe_image);
                        if (recipeImage != null) {
                            Glide.with(requireContext())
                                .load(imageUri)
                                .into(recipeImage);
                        }
                    }
                    MyRecipesFragment.this.imageUrl[0] = imageUrl;
                    Toast.makeText(requireContext(), "Image uploaded successfully", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onFailure(String error) {
                requireActivity().runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(requireContext(), "Upload failed: " + error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    /**
     * Display dialog for editing an ingredient
     */
    private void showEditIngredientDialog(Map<String, Object> ingredient, int position) {
        View dialogView = getLayoutInflater().inflate(R.layout.ingredient_input_item, null);
        
        EditText nameInput = dialogView.findViewById(R.id.et_ingredient_name);
        EditText quantityInput = dialogView.findViewById(R.id.et_ingredient_quantity);
        EditText unitInput = dialogView.findViewById(R.id.et_ingredient_unit);
        Spinner categorySpinner = dialogView.findViewById(R.id.spinner_ingredient_category);

        nameInput.setText((String) ingredient.get("name"));
        quantityInput.setText((String) ingredient.get("quantity"));
        unitInput.setText((String) ingredient.get("unit"));
        categorySpinner.setSelection(getSpinnerPosition(categorySpinner, (String) ingredient.get("category")));

        new AlertDialog.Builder(requireContext())
            .setTitle("Edit Ingredient")
            .setView(dialogView)
            .setPositiveButton("Save", (dialog, which) -> {
                Map<String, Object> updatedIngredient = new HashMap<>();
                updatedIngredient.put("name", nameInput.getText().toString());
                updatedIngredient.put("quantity", quantityInput.getText().toString());
                updatedIngredient.put("unit", unitInput.getText().toString());
                updatedIngredient.put("category", categorySpinner.getSelectedItem().toString());
                
                ingredientsList.set(position, updatedIngredient);
                ingredientsAdapter.notifyItemChanged(position);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Display dialog for editing an instruction
     */
    private void showEditInstructionDialog(String instruction, int position) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_text, null);
        EditText input = dialogView.findViewById(R.id.et_edit_text);
        input.setText(instruction);

        new AlertDialog.Builder(requireContext())
            .setTitle("Edit Instruction")
            .setView(dialogView)
            .setPositiveButton("Save", (dialog, which) -> {
                String updatedInstruction = input.getText().toString().trim();
                if (!updatedInstruction.isEmpty()) {
                    instructionsList.set(position, updatedInstruction);
                    instructionsAdapter.notifyItemChanged(position);
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Display dialog for editing a keyword
     */
    private void showEditKeywordDialog(String keyword, int position) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_text, null);
        EditText input = dialogView.findViewById(R.id.et_edit_text);
        input.setText(keyword);

        new AlertDialog.Builder(requireContext())
            .setTitle("Edit Keyword")
            .setView(dialogView)
            .setPositiveButton("Save", (dialog, which) -> {
                String updatedKeyword = input.getText().toString().trim().toLowerCase();
                if (!updatedKeyword.isEmpty() && !keywordsList.contains(updatedKeyword)) {
                    keywordsList.set(position, updatedKeyword);
                    keywordsAdapter.notifyItemChanged(position);
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Find the position of a value in a spinner
     */
    private int getSpinnerPosition(Spinner spinner, String value) {
        if (value == null) return 0;
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(value)) {
                return i;
            }
        }
        return 0;
    }

    // RecipeAdapter.OnRecipeClickListener implementation methods
    @Override
    public void onRecipeClick(Recipe recipe) {
        // Navigate to recipe detail screen
        Bundle args = new Bundle();
        args.putString("recipeId", recipe.getId());
        Navigation.findNavController(requireView())
                .navigate(R.id.action_navigation_my_recipes_to_recipeDetail, args);
    }

    @Override
    public void onEditClick(Recipe recipe) {
        // Clear existing lists
        ingredientsList.clear();
        instructionsList.clear();
        keywordsList.clear();

        // Add existing data
        ingredientsList.addAll(recipe.getIngredients());
        if (recipe.getInstructions() != null) {
            instructionsList.addAll(recipe.getInstructions());
        }
        if (recipe.getSearchKeywords() != null) {
            keywordsList.addAll(recipe.getSearchKeywords());
        }

        showEditRecipeDialog(recipe);
    }

    @Override
    public void onDeleteClick(Recipe recipe) {
        deleteRecipe(recipe);
    }

    /**
     * Delete a recipe after confirmation
     */
    private void deleteRecipe(Recipe recipe) {
        new AlertDialog.Builder(requireContext())
            .setTitle("Delete Recipe")
            .setMessage("Are you sure you want to delete this recipe?")
            .setPositiveButton("Delete", (dialog, which) -> {
                ProgressDialog progressDialog = new ProgressDialog(requireContext());
                progressDialog.show("Deleting recipe...");

                db.collection("recipes")
                    .document(recipe.getId())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        progressDialog.dismiss();
                        Toast.makeText(requireContext(), "Recipe deleted successfully", 
                            Toast.LENGTH_SHORT).show();
                        loadRecipes();
                    })
                    .addOnFailureListener(e -> {
                        progressDialog.dismiss();
                        Toast.makeText(requireContext(), "Error deleting recipe: " + e.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                    });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Display dialog for editing an existing recipe
     */
    private void showEditRecipeDialog(Recipe recipe) {
        // Create and configure bottom sheet dialog
        currentDialog = new BottomSheetDialog(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_recipe, null);
        currentDialog.setContentView(dialogView);

        // Configure bottom sheet to be full screen
        View bottomSheet = currentDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            behavior.setSkipCollapsed(true);
            
            ViewGroup.LayoutParams layoutParams = bottomSheet.getLayoutParams();
            layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT;
            bottomSheet.setLayoutParams(layoutParams);
        }

        // Set up existing data
        EditText nameInput = dialogView.findViewById(R.id.et_recipe_name);
        EditText prepTimeInput = dialogView.findViewById(R.id.et_prep_time);
        EditText cookTimeInput = dialogView.findViewById(R.id.et_cook_time);
        ImageView recipeImage = dialogView.findViewById(R.id.iv_recipe_image);

        // Pre-fill the form with existing data
        nameInput.setText(recipe.getName());
        prepTimeInput.setText(recipe.getPreparationTime());
        cookTimeInput.setText(recipe.getCookTime());
        if (recipe.getImage() != null && !recipe.getImage().isEmpty()) {
            imageUrl[0] = recipe.getImage();
            Glide.with(this)
                .load(recipe.getImage())
                .into(recipeImage);
        }

        // Set up ingredients recycler view and adapter
        RecyclerView ingredientsRecyclerView = dialogView.findViewById(R.id.rv_ingredients_list);
        View ingredientInput = dialogView.findViewById(R.id.ingredient_input);
        
        ingredientsAdapter = new IngredientListAdapter(ingredientsList, new BaseListAdapter.OnItemActionListener<Map<String, Object>>() {
            @Override
            public void onEdit(Map<String, Object> item, int position) {
                showEditIngredientDialog(item, position);
            }

            @Override
            public void onRemove(int position) {
                ingredientsList.remove(position);
                ingredientsAdapter.notifyItemRemoved(position);
            }
        });
        
        ingredientsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        ingredientsRecyclerView.setAdapter(ingredientsAdapter);

        // Set up instructions recycler view and adapter
        RecyclerView instructionsRecyclerView = dialogView.findViewById(R.id.rv_instructions_list);
        instructionsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        instructionsAdapter = new InstructionsAdapter(instructionsList, new BaseListAdapter.OnItemActionListener<String>() {
            @Override
            public void onEdit(String item, int position) {
                showEditInstructionDialog(item, position);
            }

            @Override
            public void onRemove(int position) {
                instructionsList.remove(position);
                instructionsAdapter.notifyItemRemoved(position);
            }
        });
        instructionsRecyclerView.setAdapter(instructionsAdapter);

        // Set up keywords recycler view and adapter
        RecyclerView keywordsRecyclerView = dialogView.findViewById(R.id.rv_keywords_list);
        keywordsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        keywordsAdapter = new KeywordsAdapter(keywordsList, new BaseListAdapter.OnItemActionListener<String>() {
            @Override
            public void onEdit(String item, int position) {
                showEditKeywordDialog(item, position);
            }

            @Override
            public void onRemove(int position) {
                keywordsList.remove(position);
                keywordsAdapter.notifyItemRemoved(position);
            }
        });
        keywordsRecyclerView.setAdapter(keywordsAdapter);

        // Set up button listeners for adding new items
        // Add ingredient button
        dialogView.findViewById(R.id.btn_add_ingredient).setOnClickListener(v -> {
            EditText nameInput2 = ingredientInput.findViewById(R.id.et_ingredient_name);
            Spinner categorySpinner = ingredientInput.findViewById(R.id.spinner_ingredient_category);
            EditText quantityInput = ingredientInput.findViewById(R.id.et_ingredient_quantity);
            EditText unitInput = ingredientInput.findViewById(R.id.et_ingredient_unit);

            String name = nameInput2.getText().toString().trim();
            String category = categorySpinner.getSelectedItem().toString();
            String quantity = quantityInput.getText().toString().trim();
            String unit = unitInput.getText().toString().trim();

            if (!name.isEmpty() && !quantity.isEmpty() && !unit.isEmpty()) {
                Map<String, Object> ingredient = new HashMap<>();
                ingredient.put("name", name);
                ingredient.put("category", category);
                ingredient.put("quantity", quantity);
                ingredient.put("unit", unit);
                
                ingredientsList.add(ingredient);
                ingredientsAdapter.notifyItemInserted(ingredientsList.size() - 1);
                
                // Clear input fields
                nameInput2.setText("");
                quantityInput.setText("");
                unitInput.setText("");
                categorySpinner.setSelection(0);
            } else {
                Toast.makeText(getContext(), "Please fill all ingredient fields", Toast.LENGTH_SHORT).show();
            }
        });

        // Add instruction button
        dialogView.findViewById(R.id.btn_add_instruction).setOnClickListener(v -> {
            EditText instructionInput = dialogView.findViewById(R.id.et_instruction);
            String instruction = instructionInput.getText().toString().trim();
            
            if (!instruction.isEmpty()) {
                instructionsList.add(instruction);
                instructionsAdapter.notifyItemInserted(instructionsList.size() - 1);
                instructionInput.setText("");
            }
        });

        // Add keyword button
        dialogView.findViewById(R.id.btn_add_keyword).setOnClickListener(v -> {
            EditText keywordInput = dialogView.findViewById(R.id.et_keyword);
            String keyword = keywordInput.getText().toString().trim().toLowerCase();
            
            if (!keyword.isEmpty() && !keywordsList.contains(keyword)) {
                keywordsList.add(keyword);
                keywordsAdapter.notifyItemInserted(keywordsList.size() - 1);
                keywordInput.setText("");
            }
        });

        // Set up image selection
        Button addImageButton = dialogView.findViewById(R.id.btn_add_image);
        addImageButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        });

        // Set up save button
        Button saveButton = dialogView.findViewById(R.id.btn_save_recipe);
        saveButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String prepTime = prepTimeInput.getText().toString().trim();
            String cookTime = cookTimeInput.getText().toString().trim();

            if (name.isEmpty()) {
                nameInput.setError("Recipe name is required");
                return;
            }

            // Show progress dialog
            ProgressDialog progressDialog = new ProgressDialog(requireContext());
            progressDialog.show("Updating recipe...");

            // Create updated recipe data
            Map<String, Object> updatedRecipe = new HashMap<>();
            updatedRecipe.put("name", name);
            updatedRecipe.put("preparationTime", prepTime);
            updatedRecipe.put("cookTime", cookTime);
            updatedRecipe.put("ingredients", new ArrayList<>(ingredientsList));
            updatedRecipe.put("instructions", new ArrayList<>(instructionsList));
            updatedRecipe.put("searchKeywords", new ArrayList<>(keywordsList));
            
            if (imageUrl[0] != null) {
                updatedRecipe.put("image", imageUrl[0]);
            }

            // Update the recipe in Firestore
            db.collection("recipes")
                .document(recipe.getId())
                .update(updatedRecipe)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(getContext(), "Recipe updated successfully", Toast.LENGTH_SHORT).show();
                    currentDialog.dismiss();
                    loadRecipes(); // Reload the recipes to show updated data
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(getContext(), "Failed to update recipe: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
        });

        // Set up cancel button
        Button cancelButton = dialogView.findViewById(R.id.btn_cancel);
        cancelButton.setOnClickListener(v -> currentDialog.dismiss());

        currentDialog.show();
    }

    /**
     * Reload recipes from Firestore
     */
    private void loadRecipes() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        
        db.collection("recipes")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                List<Recipe> recipes = new ArrayList<>();
                for (DocumentSnapshot document : queryDocumentSnapshots) {
                    Recipe recipe = document.toObject(Recipe.class);
                    recipe.setId(document.getId());
                    recipes.add(recipe);
                }
                adapter.updateList(recipes);
            })
            .addOnFailureListener(e -> {
                Toast.makeText(requireContext(), "Error loading recipes: " + e.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            });
    }
} 