package com.example.grocerymanagementapp

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GroceryItemDAO {
    //Be able to distinguish things through userid values
    @Query("SELECT * FROM GroceryItem")
    fun getGroceryItems(): List<GroceryItem>

    @Query("SELECT * FROM GroceryItem WHERE userId = :uid")
    fun getGroceryItems(uid: String): List<GroceryItem>

    @Query("SELECT * FROM GroceryItem WHERE itemName = :name AND userId = :uid")
    fun getGroceryItemFromName(name: String, uid: String): GroceryItem

    @Insert
    suspend fun insert(vararg item: GroceryItem)

    @Query("UPDATE GroceryItem SET quantity = quantity + :addQuant WHERE itemName = :name AND userId = :uid")
    fun updateItemQuantity(name: String, uid: String, addQuant: Double)

    @Query("SELECT EXISTS(SELECT 1 FROM GroceryItem WHERE itemName = :name AND userId = :uid)")
    fun checkIfItemExists(name: String, uid: String): Boolean

    @Query("DELETE FROM GroceryItem WHERE userId = :uid")
    suspend fun deleteUserGroceries(uid: String)

    @Query("DELETE FROM GroceryItem WHERE itemName = :name")
    suspend fun deleteItem(name: String)

    @Query("DELETE FROM GroceryItem WHERE itemId = :itemId AND userId = :userId")
    suspend fun deleteItemByUserIdAndItemId(userId: String, itemId: Int)

    @Query("SELECT * FROM GroceryItem")
    fun getGroceryItemsFlow(): Flow<List<GroceryItem>>

//    @Query("SELECT * FROM GroceryItem ORDER BY itemID ASC")
//    fun getAllItems(): Flow<List<GroceryItem>>
}