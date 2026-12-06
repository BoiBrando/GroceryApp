package com.example.grocerymanagementapp

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Delete
import androidx.room3.Transaction
import androidx.room3.Update

@Dao
interface RecipeDAO {
    @Insert
    suspend fun insertRecipe(recipe: Recipe): Long

    @Update
    suspend fun updateRecipe(recipe: Recipe)

    @Delete
    suspend fun deleteRecipe(recipe: Recipe)

    @Query("SELECT * FROM Recipe WHERE userId = :userId")
    suspend fun getRecipesByUser(userId: String): List<Recipe>

    @Transaction
    @Query("SELECT * FROM Recipe WHERE userId = :userId")
    suspend fun getRecipeWithIngredientsByUser(userId: String): List<RecipeWithIngredients>

    @Query("SELECT * FROM Recipe WHERE recipeName = :recipeName AND userId = :userId")
    suspend fun getRecipeByName(recipeName: String, userId: String): Recipe?
}
