
package com.example.grocerymanagementapp

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GroceryAdapter(private var groceryItems: List<GroceryItem>,
                     private val onDeleteClick: (GroceryItem) -> Unit,
                     private val onModifyClick: (GroceryItem) -> Unit,
                     private val onIncrementClick: (GroceryItem) -> Unit,
                     private val onDecrementClick: (GroceryItem) -> Unit) : RecyclerView.Adapter<GroceryViewHolder>() {

    // Creates a new row for the RecyclerView
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroceryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_grocery, parent, false)

        return GroceryViewHolder(view)
    }

    // Places the grocery information into the row
    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: GroceryViewHolder, position: Int) {

        val currentItem = groceryItems[position]

        holder.itemName.text = currentItem.itemName
        holder.itemQuantity.text = "Quantity: ${currentItem.quantity}"
        holder.itemExpiration.text = "Expiration Date: ${currentItem.expirationDate}"
        holder.itemDeleteButton.setOnClickListener {
            onDeleteClick(currentItem)
        }
        holder.itemModifyButton.setOnClickListener {
            onModifyClick(currentItem)
        }
        holder.itemIncrementButton.setOnClickListener {
            onIncrementClick(currentItem)
        }
        holder.itemDecrementButton.setOnClickListener {
            onDecrementClick(currentItem)
        }
    }

    // Returns the number of grocery items
    override fun getItemCount(): Int {
        return groceryItems.size
    }

    // Updates the adapter with new database information
    @SuppressLint("NotifyDataSetChanged")
    fun updateItems(newItems: List<GroceryItem>) {
        groceryItems = newItems
        notifyDataSetChanged()
    }
}