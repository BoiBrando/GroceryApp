package com.example.grocerymanagementapp

import androidx.room3.Embedded
import androidx.room3.Relation

data class RecipeWithIngredients(

    @Embedded
    val recipe: Recipe,

    @Relation(
        parentColumns = ["recipeId"],
        entityColumns = ["recipeId"]
    )
    val ingredients: List<Ingredient>
)
