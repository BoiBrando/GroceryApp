package com.example.grocerymanagementapp

data class Detection(
    val classId: Int,
    val label: String,
    val confidence: Float,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float
)