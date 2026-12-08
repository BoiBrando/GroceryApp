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
import android.widget.ArrayAdapter
import android.widget.Toast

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
        recipeDatabase = RecipeDatabase.getDatabase(this)
        recipeDao = recipeDatabase.recipeDao()
        ingredientDao = recipeDatabase.ingredientDao()
        binding.changeRecipeNameBtn.isEnabled = false
        binding.changeIngredientBtn.isEnabled = false
        binding.addIngredientToRecipeBtn.isEnabled = false
        binding.deleteIngredientBtn.isEnabled = false


        setupBackButtons()
        addRecipe()
        addIngredient()
        saveRecipe()

        openUpdateRecipeScreen()
        loadRecipeForEditing()
        setupUpdateMenuButtons()
        saveRecipeName()
        updateIngredient()
        addIngredientToRecipe()
        deleteIngredientFromRecipe()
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
        binding.updateMenuLayout.visibility = View.GONE
        binding.changeRecipeNameLayout.visibility = View.GONE
        binding.changeIngredientLayout.visibility = View.GONE
        binding.addIngredientToRecipeLayout.visibility = View.GONE
        binding.deleteIngredientLayout.visibility = View.GONE
        binding.deleteRecipeLayout.visibility = View.GONE
        binding.showRecipesLayout.visibility = View.GONE

        layout.visibility = View.VISIBLE
    }

    private fun setupBackButtons() {
        binding.goBackBtn2.setOnClickListener {
            showScreen(binding.mainMenuLayout)
        }
        binding.goBackBtnUpdate.setOnClickListener {
            clearUpdateMenu()
            showScreen(binding.mainMenuLayout)
        }
        binding.goBackBtn4.setOnClickListener {
            showScreen(binding.mainMenuLayout)
        }
        binding.goBackBtn5.setOnClickListener {
            showScreen(binding.mainMenuLayout)
        }
        binding.goBackBtnRecipeName.setOnClickListener {
            showScreen(binding.updateMenuLayout)
        }
        binding.goBackBtnIngredient.setOnClickListener {
            showScreen(binding.updateMenuLayout)
        }
        binding.goBackBtnAddIngredient.setOnClickListener {
            showScreen(binding.updateMenuLayout)
        }
        binding.goBackBtnDeleteIngredient.setOnClickListener {
            showScreen(binding.updateMenuLayout)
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

    private fun setupUpdateMenuButtons() {
        binding.changeRecipeNameBtn.setOnClickListener {
            showScreen(binding.changeRecipeNameLayout)
        }
        binding.changeIngredientBtn.setOnClickListener {
            showScreen(binding.changeIngredientLayout)
        }
        binding.addIngredientToRecipeBtn.setOnClickListener {
            showScreen(binding.addIngredientToRecipeLayout)
        }
        binding.deleteIngredientBtn.setOnClickListener {
            showScreen(binding.deleteIngredientLayout)
        }
    }

    private fun loadRecipeForEditing() {
        binding.loadRecipeBtn.setOnClickListener {
            lifecycleScope.launch {
                val uid = auth.currentUser?.uid ?: return@launch
                val recipeName = binding.updateRecipeNameInput.text.toString()
                val recipe = recipeDao.getRecipeByName(recipeName, uid)
                if (recipe != null) {
                    binding.selectedRecipeText.text = getString(R.string.selected_recipe, recipe.recipeName)
                    binding.changeRecipeNameBtn.isEnabled = true
                    binding.changeIngredientBtn.isEnabled = true
                    binding.addIngredientToRecipeBtn.isEnabled = true
                    binding.deleteIngredientBtn.isEnabled = true
                    selectedRecipe = recipe
                    setupIngredientAutocomplete()
                    binding.newRecipeNameInput.setText(recipe.recipeName)
                    selectedIngredients.clear()
                    selectedIngredients.addAll(ingredientDao.getIngredientsByRecipeId(recipe.recipeId))
                    var displayText = ""
                    selectedIngredients.forEach {
                        displayText += "${it.ingredientName} - ${it.quantityValue}\n"
                    }
                    binding.currentIngredientsText.text = displayText
                }
                else {
                    binding.selectedRecipeText.text = getString(R.string.recipe_not_found)
                    binding.changeRecipeNameBtn.isEnabled = false
                    binding.changeIngredientBtn.isEnabled = false
                    binding.addIngredientToRecipeBtn.isEnabled = false
                    binding.deleteIngredientBtn.isEnabled = false
                }
            }
        }
    }

    private fun saveRecipeName() {
        binding.saveRecipeNameBtn.setOnClickListener {
            lifecycleScope.launch {
                val recipe = selectedRecipe ?: return@launch
                val recipeName = binding.newRecipeNameInput.text.toString().trim()
                if (recipeName.isBlank()) {
                    Toast.makeText(this@RecipesActivity, "Recipe name cannot be blank", Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }
                val updatedRecipe = recipe.copy(recipeName = recipeName)
                recipeDao.updateRecipe(updatedRecipe)
                selectedRecipe = updatedRecipe
                refreshRecipeAutocomplete()
                refreshRecipeDisplay()
                showScreen(binding.updateMenuLayout)
            }
        }
    }

    private fun addIngredientToRecipe() {
        binding.saveNewIngredientBtn.setOnClickListener {
            lifecycleScope.launch {
                val recipe = selectedRecipe ?: return@launch
                val ingredientName = binding.addIngredientNameInput.text.toString()
                val quantity = binding.addIngredientQuantityInput.text.toString()
                if (ingredientName.isBlank() || quantity.isBlank()) {
                    Toast.makeText(this@RecipesActivity, "Ingredient name or quantity name cannot be blank", Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }
                val ingredient = Ingredient(
                    ingredientName = ingredientName,
                    quantityValue = quantity,
                    recipeId = recipe.recipeId
                )
                ingredientDao.insertIngredient(ingredient)
                binding.addIngredientNameInput.text?.clear()
                binding.addIngredientQuantityInput.text?.clear()
                setupIngredientAutocomplete()
                refreshRecipeDisplay()
                showScreen(binding.updateMenuLayout)
            }
        }
    }

    private fun deleteIngredientFromRecipe() {
        binding.confirmDeleteIngredientBtn.setOnClickListener {
            lifecycleScope.launch {
                val recipe = selectedRecipe ?: return@launch
                val ingredientName = binding.deleteIngredientNameInput.text.toString().trim()
                if (ingredientName.isBlank()) {
                    Toast.makeText(this@RecipesActivity, "Ingredient name cannot be blank", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val ingredient = ingredientDao.findIngredient(
                    recipe.recipeId,
                    ingredientName
                )
                if (ingredient != null) {
                    ingredientDao.deleteIngredient(ingredient)
                    binding.deleteIngredientNameInput.setText("")
                    setupIngredientAutocomplete()
                    refreshRecipeDisplay()
                    showScreen(binding.updateMenuLayout)
                }
                else {
                    Toast.makeText(this@RecipesActivity, "Ingredient not found", Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun updateIngredient() {
        binding.saveIngredientChangesBtn.setOnClickListener {
            lifecycleScope.launch {
                val recipe = selectedRecipe ?: return@launch
                val oldIngredientName = binding.oldIngredientNameInput.text.toString().trim()
                val newIngredientName = binding.newIngredientNameInput.text.toString().trim()
                val quantity = binding.editQuantityInput.text.toString().trim()
                if (oldIngredientName.isBlank() || newIngredientName.isBlank() || quantity.isBlank()) {
                    Toast.makeText(this@RecipesActivity, "Ingredient names and quantity cannot be blank",
                        Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val ingredient = ingredientDao.findIngredient(
                    recipe.recipeId,
                    oldIngredientName
                )
                if (ingredient != null) {
                    val updatedIngredient = ingredient.copy(ingredientName = newIngredientName,
                        quantityValue = quantity
                    )
                    ingredientDao.updateIngredient(updatedIngredient)
                    setupIngredientAutocomplete()
                    binding.newIngredientNameInput.setText("")
                    binding.oldIngredientNameInput.setText("")
                    binding.editQuantityInput.setText("")
                    refreshRecipeDisplay()
                    showScreen(binding.updateMenuLayout)
                }
                else {
                    Toast.makeText(this@RecipesActivity, "Ingredient not found", Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun clearUpdateMenu() {
        selectedRecipe = null
        binding.updateRecipeNameInput.setText("")
        binding.selectedRecipeText.text = getString(R.string.no_recipe_loaded)
        binding.currentIngredientsText.text = ""
        binding.newRecipeNameInput.setText("")
        binding.oldIngredientNameInput.setText("")
        binding.newIngredientNameInput.setText("")
        binding.editQuantityInput.setText("")
        binding.addIngredientNameInput.setText("")
        binding.addIngredientQuantityInput.setText("")
        binding.deleteIngredientNameInput.setText("")
        binding.deleteRecipeNameInput.setText("")
        binding.changeRecipeNameBtn.isEnabled = false
        binding.changeIngredientBtn.isEnabled = false
        binding.addIngredientToRecipeBtn.isEnabled = false
        binding.deleteIngredientBtn.isEnabled = false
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
                    Toast.makeText(this@RecipesActivity, "Recipe name cannot be blank", Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }
                val recipe = recipeDao.getRecipeByName(recipeName,uid)
                if (recipe != null) {
                    recipeDao.deleteRecipe(recipe)
                    refreshRecipeAutocomplete()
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
                Toast.makeText(this@RecipesActivity, "You cannot leave ingredient name or quantity blank", Toast.LENGTH_SHORT
                ).show()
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
                val recipeName = binding.recipeNameInput.text.toString().trim()
                if (recipeName.isBlank()) {
                    Toast.makeText(this@RecipesActivity, "Recipe name cannot be blank", Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }
                if (pendingIngredients.isEmpty()) {
                    Toast.makeText(this@RecipesActivity, "Recipe must contain at least one ingredient", Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }
                if (pendingIngredients.any {
                        it.ingredientName.isBlank() || it.quantityValue.isBlank()
                    }) {
                    Toast.makeText(this@RecipesActivity, "All ingredients must have a name and quantity", Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }
                val recipe = Recipe(
                    userId = uid,
                    recipeName = recipeName
                )
                currentRecipeId = recipeDao.insertRecipe(recipe).toInt()
                pendingIngredients.forEach { ingredient ->
                    val ingredientWithRecipeId =
                        ingredient.copy(recipeId = currentRecipeId)
                    ingredientDao.insertIngredient(ingredientWithRecipeId)
                }
                pendingIngredients.clear()
                refreshRecipeAutocomplete()
                binding.recipeNameInput.setText("")
                binding.ingredientNameInput.setText("")
                binding.quantityValueInput.setText("")
                showScreen(binding.mainMenuLayout)
            }
        }
    }

    private suspend fun refreshRecipeDisplay() {
        val recipe = selectedRecipe ?: return
        selectedIngredients.clear()
        selectedIngredients.addAll(ingredientDao.getIngredientsByRecipeId(recipe.recipeId))
        var displayText = ""
        selectedIngredients.forEach {
            displayText += "${it.ingredientName} - ${it.quantityValue}\n"
        }
        binding.currentIngredientsText.text = displayText
        binding.selectedRecipeText.text = getString(R.string.selected_recipe,recipe.recipeName)

    }

    private suspend fun refreshRecipeAutocomplete() {
        val uid =  auth.currentUser?.uid ?: return
        val recipes = recipeDao.getRecipesByUser(uid)
        val recipeNames = recipes.map { it.recipeName }
        val adapter = ArrayAdapter(this@RecipesActivity,
            android.R.layout.simple_dropdown_item_1line,recipeNames)
        binding.updateRecipeNameInput.setAdapter(adapter)
        binding.deleteRecipeNameInput.setAdapter(adapter)
    }
    private fun openUpdateRecipeScreen() {
        binding.updateRecipesBtn.setOnClickListener {
            clearUpdateMenu()
            showScreen(binding.updateMenuLayout)
            lifecycleScope.launch {
                refreshRecipeAutocomplete()
            }
        }
    }

    private suspend fun setupIngredientAutocomplete() {
        val recipe = selectedRecipe ?: return
        val ingredients = ingredientDao.getIngredientsByRecipeId(recipe.recipeId)
        val ingredientNames = ingredients.map {
            it.ingredientName
        }
        val ingredientAdapter = ArrayAdapter(this@RecipesActivity,
            android.R.layout.simple_dropdown_item_1line,
            ingredientNames)
        binding.oldIngredientNameInput.setAdapter(ingredientAdapter)
        binding.deleteIngredientNameInput.setAdapter(ingredientAdapter)
    }
}
