package com.example.grocerymanagementapp

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Delete
import androidx.room3.Transaction
import androidx.room3.Update

@Dao
interface IngredientDAO {
    @Insert
    suspend fun insertIngredient(ingredient: Ingredient)

    @Update
    suspend fun updateIngredient(ingredient: Ingredient)

    @Delete
    suspend fun deleteIngredient(ingredient: Ingredient)

    @Query("SELECT * FROM Ingredient WHERE recipeId = :recipeId")
    suspend fun getIngredientsByRecipeId(recipeId: Int): List<Ingredient>

    @Query("SELECT * FROM Ingredient WHERE recipeId = :recipeId AND ingredientName = :ingredientName")
    suspend fun findIngredient(recipeId: Int, ingredientName: String): Ingredient?
}