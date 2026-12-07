package com.example.grocerymanagementapp

import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GroceryViewHolder(itemView: View) :
    RecyclerView.ViewHolder(itemView) {

    val itemName: TextView = itemView.findViewById(R.id.itemName)
    val itemQuantity: TextView = itemView.findViewById(R.id.itemQuantity)
    val itemExpiration: TextView = itemView.findViewById(R.id.itemExpiration)
    val itemDeleteButton: Button = itemView.findViewById(R.id.itemDeleteButton)
    val itemModifyButton: Button = itemView.findViewById(R.id.itemModifyButton)
    val itemIncrementButton: Button = itemView.findViewById(R.id.itemIncrementButton)
    val itemDecrementButton: Button = itemView.findViewById(R.id.itemDecrementButton)
}