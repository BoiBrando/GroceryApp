package com.example.grocerymanagementapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.grocerymanagementapp.databinding.ActivityRecipesBinding
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.view.View
import android.widget.LinearLayout
import com.google.firebase.auth.FirebaseAuth

class RecipesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRecipesBinding
    private lateinit var recipeDatabase: RecipeDatabase
    private lateinit var recipeDao: RecipeDAO
    private lateinit var ingredientDao: IngredientDAO

    private val auth = FirebaseAuth.getInstance()
    private var currentRecipeId: Int = -1

    private var selectedRecipe: Recipe? = null

    private var selectedIngredients = mutableListOf<Ingredient>()
    private val pendingIngredients = mutableListOf<Ingredient>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRecipesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        recipeDatabase  = RecipeDatabase.getDatabase(this)
        recipeDao = recipeDatabase.recipeDao()
        ingredientDao = recipeDatabase.ingredientDao()

        setupBackButtons()

        addRecipe()
        addIngredient()
        saveRecipe()

        openUpdateRecipeScreen()
        loadRecipeForEditing()
        updateIngredient()
        saveRecipeChanges()

        deleteRecipe()
        loadRecipes()

        binding.returnToMainMenuBtn.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
        }

    }

    private fun showScreen(layout: LinearLayout) {
        binding.mainMenuLayout.visibility = View.GONE
        binding.addRecipeLayout.visibility = View.GONE
        binding.updateRecipeLayout.visibility = View.GONE
        binding.deleteRecipeLayout.visibility = View.GONE
        binding.showRecipesLayout.visibility = View.GONE

        layout.visibility = View.VISIBLE
    }

    private fun setupBackButtons() {
        binding.goBackBtn2.setOnClickListener {
            showScreen(binding.mainMenuLayout)
        }
        binding.goBackBtn3.setOnClickListener {
            showScreen(binding.mainMenuLayout)
        }
        binding.goBackBtn4.setOnClickListener {
            showScreen(binding.mainMenuLayout)
        }
        binding.goBackBtn5.setOnClickListener {
            showScreen(binding.mainMenuLayout)
        }
    }
    private fun addRecipe() {
        binding.addRecipeBtn.setOnClickListener {
            showScreen(binding.addRecipeLayout)
            pendingIngredients.clear()
            binding.recipeNameInput.text?.clear()
            binding.ingredientNameInput.text?.clear()
            binding.quantityValueInput.text?.clear()
        }
    }

    private fun loadRecipeForEditing() {
        binding.loadRecipeBtn.setOnClickListener {
            lifecycleScope.launch {
                val uid = auth.currentUser?.uid ?: return@launch
                val recipeName = binding.updateRecipeNameInput.text.toString()
                val recipe = recipeDao.getRecipeByName(recipeName,uid)
                if (recipe != null) {
                    selectedRecipe = recipe
                    binding.newRecipeNameInput.setText(recipe.recipeName)
                    selectedIngredients.clear()
                    selectedIngredients.addAll(ingredientDao.getIngredientsByRecipeId(recipe.recipeId))
                    var displayText = ""
                    selectedIngredients.forEach {
                        displayText += "${it.ingredientName} - ${it.quantityValue}\n"
                    }
                    binding.currentIngredientsText.text = displayText
            }
            }
        }
    }


    private fun saveRecipeChanges() {
        binding.saveRecipeChangesBtn.setOnClickListener {
            lifecycleScope.launch {
                val recipe = selectedRecipe ?: return@launch
                val updatedRecipe = recipe.copy(recipeName = binding.newRecipeNameInput.text.toString())
                recipeDao.updateRecipe(updatedRecipe)
                showScreen(binding.mainMenuLayout)
            }
        }
    }
    private fun updateIngredient() {
        binding.updateIngredientBtn.setOnClickListener {
            lifecycleScope.launch {
                val recipe = selectedRecipe ?: return@launch
                val ingredient = ingredientDao.findIngredient(recipe.recipeId, binding.editIngredientNameInput.text.toString())
                if (ingredient != null) {
                    val updatedIngredient = ingredient.copy(ingredientName = binding.newIngredientNameInput.text.toString(),
                        quantityValue = binding.editQuantityInput.text.toString())
                    ingredientDao.updateIngredient(updatedIngredient)
                }
            }
        }
    }
    private fun deleteRecipe() {
        binding.deleteRecipeBtn.setOnClickListener {
            showScreen(binding.deleteRecipeLayout)
        }
        binding.confirmDeleteRecipeBtn.setOnClickListener {
            lifecycleScope.launch {
                val uid = auth.currentUser?.uid ?: return@launch
                val recipeName = binding.deleteRecipeNameInput.text.toString()
                if (recipeName.isBlank()) {
                    return@launch
                }
                val recipe = recipeDao.getRecipeByName(recipeName,uid)
                if (recipe != null) {
                    recipeDao.deleteRecipe(recipe)
                    binding.deleteRecipeNameInput.setText("")

                    showScreen(binding.mainMenuLayout)
                }
            }
        }
    }
    private fun loadRecipes() {
        binding.showRecipesBtn.setOnClickListener {
            showScreen(binding.showRecipesLayout)
            lifecycleScope.launch {
                val uid = auth.currentUser?.uid ?: return@launch
                val recipesWithIngredients = recipeDao.getRecipeWithIngredientsByUser(uid)
                val displayText = buildString {
                    recipesWithIngredients.forEach { recipeData ->
                        append("Recipe:")
                        append(recipeData.recipe.recipeName)
                        append("\n")

                        if (recipeData.ingredients.isEmpty()) {
                            append("No ingredients\n")
                        } else {
                            recipeData.ingredients.forEach { ingredient ->
                                append(" . ")
                                append(ingredient.ingredientName)
                                append(" - ")
                                append(ingredient.quantityValue)
                                append("\n")
                            }
                            append("\n")
                        }
                    }
                }
                binding.recipesTextView.text = displayText
            }
        }
    }
    private fun addIngredient() {
        binding.addIngredientBtn.setOnClickListener {

            val ingredientName = binding.ingredientNameInput.text.toString()
            val quantity = binding.quantityValueInput.text.toString()
            if (ingredientName.isBlank() || quantity.isBlank()) {
                return@setOnClickListener
            }
            val ingredient = Ingredient(
                quantityValue = quantity,
                ingredientName = ingredientName,
                recipeId = 0
            )
            pendingIngredients.add(ingredient)

            binding.ingredientNameInput.text?.clear()
            binding.quantityValueInput.text?.clear()
        }
    }

    private fun saveRecipe() {
        binding.saveRecipeBtn.setOnClickListener {
            lifecycleScope.launch {
                val uid = auth.currentUser?.uid ?: return@launch
                val recipeName = binding.recipeNameInput.text.toString()
                if (recipeName.isBlank()) {
                    return@launch
                }
                val recipe = Recipe(
                    userId = uid,
                    recipeName = recipeName
                )
                currentRecipeId = recipeDao.insertRecipe(recipe).toInt()
                pendingIngredients.forEach { ingredient ->
                    val ingredientWithRecipeId = ingredient.copy(recipeId = currentRecipeId)
                    ingredientDao.insertIngredient(ingredientWithRecipeId)
                }
                pendingIngredients.clear()
                binding.recipeNameInput.setText("")
                binding.ingredientNameInput.setText("")
                binding.quantityValueInput.setText("")

                showScreen(binding.mainMenuLayout)

            }
        }
    }

    private fun openUpdateRecipeScreen() {
        binding.updateRecipesBtn.setOnClickListener {
            showScreen(binding.updateRecipeLayout)
        }
    }
}