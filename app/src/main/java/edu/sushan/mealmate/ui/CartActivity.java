package edu.sushan.mealmate.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ItemTouchHelper;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import edu.sushan.mealmate.R;
import edu.sushan.mealmate.adapters.CartAdapter;
import edu.sushan.mealmate.models.CartItem;
import edu.sushan.mealmate.models.MealPlan;
import edu.sushan.mealmate.models.Recipe;
import edu.sushan.mealmate.utils.SwipeToActionCallback;
import android.widget.ArrayAdapter;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.content.Context;
import edu.sushan.mealmate.utils.ShakeDetector;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartItemActionListener {
    // UI components
    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private List<Object> cartItems;
    private TextView emptyCartView;
    
    // Firebase components
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    
    // Contact selection constants
    private static final int CONTACT_PERMISSION_CODE = 100;
    private static final int PICK_CONTACT = 101;
    
    // FAB menu components
    private boolean isFabMenuOpen = false;
    private LinearLayout fabMenu;
    private FloatingActionButton fabMain;
    private FloatingActionButton fabClearCart;
    private FloatingActionButton fabDelegate;
    private FloatingActionButton fabImportIngredients;
    private FloatingActionButton fabAddItem;
    
    // Shake detection components
    private ShakeDetector shakeDetector;
    private SensorManager sensorManager;
    private Vibrator vibrator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Shopping Cart");
        
        initializeViews();
        loadCartItems();
        setupShakeDetector();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.cart_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Initialize all views and set up listeners
     */
    private void initializeViews() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        recyclerView = findViewById(R.id.rv_cart_items);
        emptyCartView = findViewById(R.id.tv_empty_cart);
        cartItems = new ArrayList<>();
        
        adapter = new CartAdapter(cartItems, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fabMenu = findViewById(R.id.fab_menu);
        fabMain = findViewById(R.id.fab_main);
        fabClearCart = findViewById(R.id.fab_clear_cart);
        fabDelegate = findViewById(R.id.fab_delegate);
        fabImportIngredients = findViewById(R.id.fab_import_ingredients);
        fabAddItem = findViewById(R.id.fab_add_item);

        fabMain.setOnClickListener(v -> toggleFabMenu());
        fabClearCart.setOnClickListener(v -> {
            showClearCartConfirmation();
            closeFabMenu();
        });
        fabDelegate.setOnClickListener(v -> {
            showSharingOptions();
            closeFabMenu();
        });
        fabImportIngredients.setOnClickListener(v -> {
            importIngredientsFromMealPlan();
            closeFabMenu();
        });
        fabAddItem.setOnClickListener(v -> {
            showAddItemDialog();
            closeFabMenu();
        });

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new SwipeToActionCallback(adapter, this));
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    /**
     * Load cart items from Firestore and organize them by category
     */
    private void loadCartItems() {
        String userId = auth.getCurrentUser().getUid();
        db.collection("shopping_cart")
            .whereEqualTo("userId", userId)
            .addSnapshotListener((value, error) -> {
                if (error != null) {
                    Toast.makeText(this, "Error loading cart items", Toast.LENGTH_SHORT).show();
                    return;
                }

                Map<String, List<CartItem>> itemsByCategory = new TreeMap<>();
                
                for (QueryDocumentSnapshot doc : value) {
                    CartItem item = doc.toObject(CartItem.class);
                    item.setId(doc.getId());
                    String category = item.getCategory() != null ? item.getCategory() : "Other";
                    
                    if (!itemsByCategory.containsKey(category)) {
                        itemsByCategory.put(category, new ArrayList<>());
                    }
                    itemsByCategory.get(category).add(item);
                }
                
                cartItems.clear();
                for (Map.Entry<String, List<CartItem>> entry : itemsByCategory.entrySet()) {
                    cartItems.add(entry.getKey());
                    cartItems.addAll(entry.getValue());
                }
                
                if (cartItems.isEmpty()) {
                    emptyCartView.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    emptyCartView.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }
                
                adapter.notifyDataSetChanged();
            });
    }

    // CartAdapter.OnCartItemActionListener implementation methods
    @Override
    public void onItemChecked(CartItem item, boolean isChecked) {
        db.collection("shopping_cart")
            .document(item.getId())
            .update("purchased", isChecked);
    }

    @Override
    public void onDeleteItem(CartItem item) {
        new AlertDialog.Builder(this)
            .setTitle("Delete Item")
            .setMessage("Are you sure you want to delete this item?")
            .setPositiveButton("Delete", (dialog, which) -> {
                db.collection("shopping_cart")
                    .document(item.getId())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Item deleted successfully", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to delete item", Toast.LENGTH_SHORT).show();
                    });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    public void onEditItem(CartItem item) {
        showEditItemDialog(item);
    }

    /**
     * Display dialog for adding a new item to the cart
     */
    private void showAddItemDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_cart_item, null);
        
        TextInputEditText etItemName = dialogView.findViewById(R.id.et_item_name);
        TextInputEditText etQuantity = dialogView.findViewById(R.id.et_quantity);
        TextInputEditText etUnit = dialogView.findViewById(R.id.et_unit);
        Spinner categorySpinner = dialogView.findViewById(R.id.spinner_item_category);

        new AlertDialog.Builder(this)
            .setTitle("Add Shopping Item")
            .setView(dialogView)
            .setPositiveButton("Add", (dialog, which) -> {
                String name = etItemName.getText().toString().trim();
                String quantity = etQuantity.getText().toString().trim();
                String unit = etUnit.getText().toString().trim();
                String category = categorySpinner.getSelectedItem().toString();

                if (!name.isEmpty()) {
                    CartItem item = new CartItem(name, quantity, unit);
                    item.setUserId(auth.getCurrentUser().getUid());
                    item.setCategory(category);
                    
                    db.collection("shopping_cart")
                        .add(item)
                        .addOnSuccessListener(documentReference -> {
                            Toast.makeText(this, "Item added successfully", 
                                Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Error adding item: " + e.getMessage(), 
                                Toast.LENGTH_SHORT).show();
                        });
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Import ingredients from today's meal plan into the shopping cart
     */
    private void importIngredientsFromMealPlan() {
        String userId = auth.getCurrentUser().getUid();
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        final List<CartItem> allItemsToAdd = new ArrayList<>();

        db.collection("meal_plans")
            .document(userId)
            .collection(today)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                int totalRecipes = 0;
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    MealPlan mealPlan = document.toObject(MealPlan.class);
                    if (mealPlan != null && mealPlan.getRecipeId() != null) {
                        totalRecipes++;
                        fetchRecipeIngredients(mealPlan.getRecipeId(), allItemsToAdd, totalRecipes, queryDocumentSnapshots.size());
                    }
                }
            })
            .addOnFailureListener(e -> 
                Toast.makeText(this, "Error importing ingredients: " + e.getMessage(), 
                    Toast.LENGTH_SHORT).show());
    }

    /**
     * Fetch recipe ingredients from Firestore for a specific recipe
     */
    private void fetchRecipeIngredients(String recipeId, List<CartItem> allItemsToAdd, int currentRecipe, int totalRecipes) {
        db.collection("recipes")
            .document(recipeId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                Recipe recipe = documentSnapshot.toObject(Recipe.class);
                if (recipe != null) {
                    List<CartItem> recipeItems = prepareCartItems(recipe);
                    allItemsToAdd.addAll(recipeItems);
                    
                    if (currentRecipe == totalRecipes) {
                        addItemsBatch(allItemsToAdd);
                    }
                }
            });
    }

    /**
     * Convert recipe ingredients to cart items
     */
    private List<CartItem> prepareCartItems(Recipe recipe) {
        String userId = auth.getCurrentUser().getUid();
        List<CartItem> items = new ArrayList<>();
        
        for (Map<String, Object> ingredient : recipe.getIngredients()) {
            String name = (String) ingredient.get("name");
            String quantity = (String) ingredient.get("quantity");
            String unit = (String) ingredient.get("unit");
            String category = determineCategory(name);
            
            CartItem cartItem = new CartItem(name, quantity, unit);
            cartItem.setUserId(userId);
            cartItem.setCategory(category);
            items.add(cartItem);
        }
        
        return items;
    }

    /**
     * Add multiple items to the cart in a batch operation
     */
    private void addItemsBatch(List<CartItem> items) {
        if (items.isEmpty()) return;
        
        int totalItems = items.size();
        final int[] addedItems = {0};
        
        for (CartItem item : items) {
            db.collection("shopping_cart")
                .add(item)
                .addOnSuccessListener(documentReference -> {
                    addedItems[0]++;
                    if (addedItems[0] == totalItems) {
                        Toast.makeText(this, "All ingredients imported successfully", 
                            Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> 
                    Toast.makeText(this, "Error adding ingredients: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show());
        }
    }

    /**
     * Determine the appropriate category for an item based on its name
     */
    private String determineCategory(String itemName) {
        Map<String, List<String>> categoryKeywords = new HashMap<>();
        
        categoryKeywords.put("Vegetables", Arrays.asList(
            "tomato", "onion", "garlic", "lettuce", "carrot", "potato", "vegetable",
            "cucumber", "pepper", "celery", "mushroom"));
        
        categoryKeywords.put("Fruits", Arrays.asList(
            "apple", "banana", "orange", "grape", "berry", "fruit"));
        
        categoryKeywords.put("Meat", Arrays.asList(
            "chicken", "beef", "pork", "lamb", "turkey", "meat"));
        
        categoryKeywords.put("Seafood", Arrays.asList(
            "fish", "salmon", "shrimp", "crab", "tuna"));
        
        categoryKeywords.put("Dairy", Arrays.asList(
            "milk", "cheese", "yogurt", "cream", "butter", "egg"));
        
        categoryKeywords.put("Grains", Arrays.asList(
            "flour", "rice", "pasta", "bread", "cereal", "oat"));
        
        categoryKeywords.put("Spices", Arrays.asList(
            "pepper", "salt", "spice", "powder", "seasoning"));
        
        categoryKeywords.put("Herbs", Arrays.asList(
            "basil", "thyme", "oregano", "parsley", "cilantro", "herb"));
        
        categoryKeywords.put("Condiments", Arrays.asList(
            "sauce", "oil", "vinegar", "ketchup", "mayonnaise", "mustard"));
        
        String lowerCaseItem = itemName.toLowerCase();
        for (Map.Entry<String, List<String>> entry : categoryKeywords.entrySet()) {
            for (String keyword : entry.getValue()) {
                if (lowerCaseItem.contains(keyword)) {
                    return entry.getKey();
                }
            }
        }
        
        return "Other";
    }

    /**
     * Show options for sharing the shopping list
     */
    private void showSharingOptions() {
        shareCartItems();
    }

    /**
     * Share cart items via text message or other sharing options
     */
    private void shareCartItems() {
        StringBuilder messageBuilder = new StringBuilder("Shopping List:\n\n");
        String currentCategory = null;

        for (Object item : cartItems) {
            if (item instanceof String) {
                currentCategory = (String) item;
                messageBuilder.append("\n").append(currentCategory).append(":\n");
            } else if (item instanceof CartItem) {
                CartItem cartItem = (CartItem) item;
                messageBuilder.append("- ")
                    .append(cartItem.getName())
                    .append(" (")
                    .append(cartItem.getQuantity())
                    .append(" ")
                    .append(cartItem.getUnit())
                    .append(")\n");
            }
        }

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, messageBuilder.toString());
        startActivity(Intent.createChooser(shareIntent, "Share Shopping List"));
    }

    /**
     * Show confirmation dialog before clearing the cart
     */
    private void showClearCartConfirmation() {
        new AlertDialog.Builder(this)
            .setTitle("Clear Cart")
            .setMessage("Are you sure you want to clear all items from your cart?")
            .setPositiveButton("Clear", (dialog, which) -> clearCart())
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Remove all items from the cart
     */
    private void clearCart() {
        String userId = auth.getCurrentUser().getUid();
        db.collection("shopping_cart")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    document.getReference().delete();
                }
                Toast.makeText(this, "Cart cleared successfully", Toast.LENGTH_SHORT).show();
            })
            .addOnFailureListener(e -> 
                Toast.makeText(this, "Error clearing cart: " + e.getMessage(), 
                    Toast.LENGTH_SHORT).show());
    }

    /**
     * Toggle the visibility of the FAB menu
     */
    private void toggleFabMenu() {
        if (!isFabMenuOpen) {
            showFabMenu();
        } else {
            closeFabMenu();
        }
    }

    /**
     * Display the FAB menu with animation
     */
    private void showFabMenu() {
        isFabMenuOpen = true;
        fabMenu.setVisibility(View.VISIBLE);
        fabMain.animate().rotation(270f).setDuration(300);
        
        fabAddItem.setTranslationY(100f);
        fabClearCart.setTranslationY(100f);
        fabDelegate.setTranslationY(100f);
        fabImportIngredients.setTranslationY(100f);
        
        fabAddItem.setVisibility(View.VISIBLE);
        fabClearCart.setVisibility(View.VISIBLE);
        fabDelegate.setVisibility(View.VISIBLE);
        fabImportIngredients.setVisibility(View.VISIBLE);

        fabAddItem.animate().translationY(0).alpha(1f).setDuration(300).setStartDelay(0);
        fabClearCart.animate().translationY(0).alpha(1f).setDuration(300).setStartDelay(50);
        fabDelegate.animate().translationY(0).alpha(1f).setDuration(300).setStartDelay(100);
        fabImportIngredients.animate().translationY(0).alpha(1f).setDuration(300).setStartDelay(150);
    }

    /**
     * Hide the FAB menu with animation
     */
    private void closeFabMenu() {
        isFabMenuOpen = false;
        fabMain.animate().rotation(90f).setDuration(300);
        
        fabImportIngredients.animate().translationY(100f).alpha(0f).setDuration(300).setStartDelay(0);
        fabDelegate.animate().translationY(100f).alpha(0f).setDuration(300).setStartDelay(50);
        fabClearCart.animate().translationY(100f).alpha(0f).setDuration(300).setStartDelay(100);
        fabAddItem.animate().translationY(100f).alpha(0f).setDuration(300).setStartDelay(150)
            .withEndAction(() -> {
                if (!isFabMenuOpen) {
                    fabMenu.setVisibility(View.GONE);
                    fabAddItem.setVisibility(View.GONE);
                    fabClearCart.setVisibility(View.GONE);
                    fabDelegate.setVisibility(View.GONE);
                    fabImportIngredients.setVisibility(View.GONE);
                }
            });
    }

    /**
     * Display dialog for editing an existing cart item
     */
    private void showEditItemDialog(CartItem item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Item");
        
        View view = getLayoutInflater().inflate(R.layout.dialog_add_cart_item, null);
        TextInputEditText etItemName = view.findViewById(R.id.et_item_name);
        TextInputEditText etQuantity = view.findViewById(R.id.et_quantity);
        TextInputEditText etUnit = view.findViewById(R.id.et_unit);
        Spinner spinnerCategory = view.findViewById(R.id.spinner_item_category);
        
        etItemName.setText(item.getName());
        etQuantity.setText(item.getQuantity());
        etUnit.setText(item.getUnit());
        
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.ingredient_categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
        
        int categoryPosition = adapter.getPosition(item.getCategory());
        if (categoryPosition != -1) {
            spinnerCategory.setSelection(categoryPosition);
        }
        
        builder.setView(view);
        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = etItemName.getText().toString().trim();
            String quantity = etQuantity.getText().toString().trim();
            String unit = etUnit.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();
            
            if (!name.isEmpty()) {
                Map<String, Object> updates = new HashMap<>();
                updates.put("name", name);
                updates.put("quantity", quantity);
                updates.put("unit", unit);
                updates.put("category", category);
                
                db.collection("shopping_cart")
                    .document(item.getId())
                    .update(updates)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Item updated successfully", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to update item", Toast.LENGTH_SHORT).show();
                    });
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    /**
     * Set up shake detection for clearing the cart
     */
    private void setupShakeDetector() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        
        shakeDetector = new ShakeDetector();
        shakeDetector.setOnShakeListener(() -> {
            vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE));
            showClearCartConfirmation();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Register shake detector when activity is visible
        Sensor accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        if (accelerometer != null) {
            sensorManager.registerListener(shakeDetector, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Unregister shake detector when activity is not visible
        sensorManager.unregisterListener(shakeDetector);
    }
} 