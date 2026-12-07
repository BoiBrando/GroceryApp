package com.example.grocerymanagementapp

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GroceryItemDAO {
    //Be able to distinguish things through userid values
    @Query("SELECT * FROM GroceryItem ORDER BY itemName ASC")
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

    @Query("DELETE FROM GroceryItem WHERE itemName = :name AND userId = :uid")
    fun deleteItem(name: String, uid: String)

    @Query("DELETE FROM GroceryItem WHERE itemId = :itemId AND userId = :userId")
    suspend fun deleteItemByUserIdAndItemId(userId: String, itemId: Int)

    @Query("SELECT * FROM GroceryItem")
    fun getGroceryItemsFlow(): Flow<List<GroceryItem>>

    @Query("SELECT * FROM GroceryItem WHERE userId = :uid")
    fun getGroceryItemsFlow(uid : String) : Flow<List<GroceryItem>>

    @Query("UPDATE GroceryItem SET quantity = quantity + :newQuant WHERE itemName = :name AND userId = :uid")
    fun incrementQuantityBy(newQuant: Double, name: String, uid: String)

    @Query("UPDATE GroceryItem SET quantity = quantity + 1 WHERE itemName = :name AND userId = :uid")
    fun incrementQuantity(name: String, uid: String)

    @Query("UPDATE GroceryItem SET quantity = quantity - 1 WHERE itemName = :name AND userID = :uid")
    fun decrementQuantity(name: String, uid: String)

    @Query("UPDATE GroceryItem SET quantity = :newQuant AND expirationDate = :newExpir WHERE itemName = :name AND userID = :uid")
    fun modifyItem(newQuant: Double, newExpir: String, name: String, uid: String)

    @Query ("SELECT * FROM GroceryItem WHERE itemName = :name AND userId = :uid")
    fun getItem(name: String, uid: String): GroceryItem

    @Query ("SELECT * FROM GroceryItem WHERE userId = :uid ORDER BY itemName ASC")
    fun getGroceryItemsFlowNameASC(uid: String): List<GroceryItem>

    @Query ("SELECT * FROM GroceryItem WHERE userId = :uid ORDER BY expirationDate DESC")
    fun getGroceryItemsFlowExpDESC(uid: String): List<GroceryItem>

    @Query ("SELECT * FROM GroceryItem WHERE userId = :uid ORDER BY foodType ASC")
    fun getGroceryItemsFlowTypeASC(uid: String): List<GroceryItem>

//    @Query("SELECT * FROM GroceryItem ORDER BY itemID ASC")
//    fun getAllItems(): Flow<List<GroceryItem>>
}