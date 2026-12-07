package com.example.grocerymanagementapp

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DisplayFoodItemsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var groceryAdapter: GroceryAdapter
    private lateinit var personalDatabase: PersonalDatabase

    private lateinit var auth : FirebaseAuth


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser!!.uid

        setContentView(R.layout.activity_display_items)

        personalDatabase = PersonalDatabase.getDatabase(this)

        recyclerView = findViewById(R.id.recyclerView)

        // Configure RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Attach adapter
        groceryAdapter = GroceryAdapter(
            emptyList(),

            onDeleteClick = { item ->
                lifecycleScope.launch(Dispatchers.IO) {
                    personalDatabase.dao.deleteItem(item.itemName, item.userId)
                }
            },

            onModifyClick = { item ->
                val intent = Intent(this, ModifyItemActivity::class.java).apply{

                }
                intent.putExtra("NAME", item.itemName)
                startActivity(intent)
            },

            onIncrementClick = { item ->
                lifecycleScope.launch(Dispatchers.IO) {
                    personalDatabase.dao.incrementQuantity(item.itemName, item.userId)
                }
            },

            onDecrementClick = { item ->
                lifecycleScope.launch(Dispatchers.IO) {
                    personalDatabase.dao.decrementQuantity(item.itemName, item.userId)
                }
            }
        )

        recyclerView.adapter = groceryAdapter

        // Retrieve items from Room
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                personalDatabase.dao.getGroceryItemsFlow(uid).flowOn(Dispatchers.IO).collect {
                    groceryItems -> groceryAdapter.updateItems(groceryItems)
                    // Updates the view
                    groceryAdapter.updateItems(groceryItems)
                }

            }
        }

        // Return button
        findViewById<Button>(R.id.returnButton).setOnClickListener {
            finish()
        }
        findViewById<Button>(R.id.itemAddButton).setOnClickListener {
            val intent = Intent(this, AddItemActivity::class.java).apply {
            }

            startActivity(intent)
            lifecycleScope.launch {
                val groceryItems = withContext(Dispatchers.IO) {
                    personalDatabase.dao.getGroceryItems(uid)
                }

                // Update RecyclerView
                groceryAdapter.updateItems(groceryItems)
            }
        }
        findViewById<Button>(R.id.itemSortButton).setOnClickListener {

            val sortOptions = arrayOf(
                "Alphabetical",
                "Expiring First",
                "Food Type"
            )

            AlertDialog.Builder(this)
                .setTitle("Sort by:")
                .setItems(sortOptions) { dialog, which ->

                    lifecycleScope.launch {

                        val groceryItems = withContext(Dispatchers.IO) {

                            when (which) {
                                0 -> personalDatabase.dao.getGroceryItemsFlowNameASC(uid)
                                1 -> personalDatabase.dao.getGroceryItemsFlowExpDESC(uid)
                                2 -> personalDatabase.dao.getGroceryItemsFlowTypeASC(uid)
                                else -> emptyList()
                            }
                        }

                        groceryAdapter.updateItems(groceryItems)
                    }
                }
                .show()
        }
    }
}