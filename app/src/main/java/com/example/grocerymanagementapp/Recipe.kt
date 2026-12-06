package com.example.grocerymanagementapp

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity
data class Recipe(
    @PrimaryKey(autoGenerate = true) val recipeId: Int = 0,
    val userId: String,
    var recipeName: String
)
