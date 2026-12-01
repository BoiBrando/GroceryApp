package com.example.grocerymanagementapp

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DisplayFoodItemsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var groceryAdapter: GroceryAdapter
    private lateinit var personalDatabase: PersonalDatabase

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_display_items)

        personalDatabase = PersonalDatabase.getDatabase(this)

        recyclerView = findViewById(R.id.recyclerView)

        // Configure RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Attach adapter
        groceryAdapter = GroceryAdapter(emptyList()) {
            item -> lifecycleScope.launch(Dispatchers.IO) {
                personalDatabase.dao.deleteItem(item.itemName)
            }

        }
        recyclerView.adapter = groceryAdapter

        // Retrieve items from Room
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                personalDatabase.dao.getGroceryItemsFlow().flowOn(Dispatchers.IO).collect {
                    groceryItems -> groceryAdapter.updateItems(groceryItems)
                    }
            }
        }

        // Return button
        findViewById<Button>(R.id.returnButton).setOnClickListener {
            finish()
        }
        findViewById<Button>(R.id.itemAddButton).setOnClickListener {
            lifecycleScope.launch(Dispatchers.IO) {
                // NEXT TO ADD: CHECK IF ITEM EXISTS BEFORE ADDING IT
                //if(personalDatabase.dao.checkIfItemExists("Zucchini"))
                personalDatabase.dao.insert(GroceryItem(1001, 1001, "Zucchini", 1.0, "12/25/26", "Vegetable", "someone"))
            }
            lifecycleScope.launch {
                val groceryItems = withContext(Dispatchers.IO) {
                    personalDatabase.dao.getGroceryItems()
                }

                // Update RecyclerView
                groceryAdapter.updateItems(groceryItems)
            }
        }
    }
}