package com.example.grocerymanagementapp

import androidx.room3.Database
import androidx.room3.RoomDatabase
import android.content.Context
import androidx.room3.Room

@Database(
    entities = [
        Recipe::class,
        Ingredient::class
    ],
    version = 2,
    exportSchema =  false
)

abstract class RecipeDatabase: RoomDatabase() {

    abstract fun recipeDao(): RecipeDAO
    abstract fun ingredientDao(): IngredientDAO

    companion object {
        @Volatile
        private var INSTANCE: RecipeDatabase? = null

        fun getDatabase(context: Context): RecipeDatabase {
            return INSTANCE ?: synchronized(this) {
                val recipeDatabase = Room.databaseBuilder(
                    context.applicationContext,
                    RecipeDatabase::class.java,
                    "RecipeDatabase"
                )
                    .fallbackToDestructiveMigration()
                    .build()


                INSTANCE = recipeDatabase
                return recipeDatabase
            }
        }
    }
}